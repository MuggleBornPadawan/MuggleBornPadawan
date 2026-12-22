#!/usr/bin/env bb
;; rag.bb — minimal local code RAG for Clojure repos.
;;
;; Commands:
;;   bb rag.bb index  [--root DIR] [--force]
;;   bb rag.bb search [--root DIR] [--query "..."] [--k 5] [--no-index]
;;   bb rag.bb ask    [--root DIR] [--query "..."] [--k 5] [--no-index]
;;                    [--endpoint URL] [--model NAME] [--allow-remote]
;;
;; Requires: babashka (edamame/cheshire built in), sqlite3 CLI with FTS5.
;; Env: RAG_ENDPOINT, RAG_MODEL, RAG_API_KEY.

(ns rag
  (:require
   [babashka.fs :as fs]
   [babashka.http-client :as http]
   [babashka.process :as p]
   [cheshire.core :as json]
   [clojure.string :as str]
   [edamame.core :as edamame]))

(def default-endpoint "http://localhost:8080/v1/chat/completions")
(def default-model "local")

(def max-chunk-chars 2400)
(def max-chunk-lines 80)
(def max-query-terms 8)
(def max-fts-terms 16)

(def stop-words
  #{"the" "a" "an" "and" "or" "of" "to" "in" "on" "for" "is" "are"
    "how" "does" "do" "what" "where" "why" "with" "from" "by" "be"
    "this" "that" "it" "as" "at" "i" "we" "you" "can" "should"
    "would" "could" "my" "me" "use" "using" "function" "code"})

(def ignore-dirs
  #{"target" ".git" ".rag" "node_modules" ".cpcache" "classes" "out" ".clj-kondo"})

(def clj-exts #{".clj" ".cljc" ".cljs" ".bb"})

(def named-heads
  #{'defn 'defn- 'defmacro 'defmulti 'defonce 'def 'defmethod
    'defprotocol 'defrecord 'deftype 'definterface 'deftest 'defspec
    'declare 'ns})

;; ---------------------------------------------------------------------------
;; CLI args

(defn parse-args [args]
  (loop [xs (vec args)
         m {}]
    (if (empty? xs)
      m
      (let [x (first xs)
            more (subvec xs 1)]
        (if (str/starts-with? x "--")
          (let [k (keyword (subs x 2))]
            (if (and (seq more) (not (str/starts-with? (first more) "--")))
              (recur (subvec (vec more) 1) (assoc m k (first more)))
              (recur more (assoc m k true))))
          (recur more (assoc m :cmd x)))))))

;; ---------------------------------------------------------------------------
;; SQLite via system CLI (no bb pod download)

(defn sqlite-json [db sql]
  (let [r @(p/process ["sqlite3" "-json" db]
                      {:in sql :out :string :err :string})]
    (when-not (zero? (:exit r))
      (throw (ex-info "sqlite3 failed"
                      {:exit (:exit r) :err (:err r)})))
    (let [out (str/trim (:out r))]
      (if (empty? out) [] (json/parse-string out)))))

(defn sql-str [s]
  (str "'" (str/replace (str s) "'" "''") "'"))

(def schema-sql
  (str
   "CREATE TABLE IF NOT EXISTS files (\n"
   "  path TEXT PRIMARY KEY,\n"
   "  mtime INTEGER NOT NULL,\n"
   "  size INTEGER NOT NULL\n"
   ");\n"
   "CREATE VIRTUAL TABLE IF NOT EXISTS code_chunks USING fts5(\n"
   "  file_path UNINDEXED,\n"
   "  ns,\n"
   "  symbol_name,\n"
   "  keywords,\n"
   "  line_start UNINDEXED,\n"
   "  line_end UNINDEXED,\n"
   "  code,\n"
   "  tokenize = 'unicode61 tokenchars ''-_!?/'''\n"
   ");\n"))

(def bm25-weights "0.0, 2.0, 4.0, 2.0, 0.0, 0.0, 1.0")

;; ---------------------------------------------------------------------------
;; Project root / file discovery

(defn git-root [dir]
  (try
    (let [r @(p/sh ["git" "-C" dir "rev-parse" "--show-toplevel"])]
      (when (zero? (:exit r))
        (str/trim (:out r))))
    (catch Exception _ nil)))

(defn project-root [opts]
  (let [root (if (:root opts)
               (str (fs/absolutize (str (:root opts))))
               (or (git-root (str (fs/cwd))) (str (fs/cwd))))]
    (str (fs/canonicalize root))))

(defn db-path [root]
  (str (fs/path root ".rag" "index.db")))

(defn ignored-rel? [rel]
  (boolean (some ignore-dirs (str/split rel #"/"))))

(defn clj-file? [p]
  (contains? clj-exts (str (fs/extension p))))

(defn glob-ext [dir ext]
  (try
    (map str (fs/glob dir (str "**" ext)))
    (catch Exception _ [])))

(defn list-files [root]
  (let [root-path (fs/path root)
        default-dirs (filter #(fs/directory? (fs/path root-path %)) ["src" "test"])
        dirs (if (seq default-dirs)
               (map #(fs/path root-path %) default-dirs)
               [root-path])]
    (->> dirs
         (mapcat (fn [d] (mapcat #(glob-ext (str d) %) (sort clj-exts))))
         (filter #(fs/regular-file? %))
         (map #(str (fs/relativize root-path %)))
         (remove ignored-rel?)
         (sort)
         (distinct))))

;; ---------------------------------------------------------------------------
;; Top-level form scanning (balanced reader-aware scanner)

(defn skip-trivia
  "Skip whitespace, commas and line comments. Returns [idx line]."
  [s i line]
  (let [n (count s)]
    (loop [i i line line]
      (if (>= i n)
        [i line]
        (let [c (.charAt s i)]
          (cond
            (= c \newline) (recur (inc i) (inc line))
            (or (Character/isWhitespace c) (= c \,)) (recur (inc i) line)
            (= c \;) (let [j (str/index-of s "\n" i)]
                       (recur (if j j n) line))
            :else [i line]))))))

(defn scan-delimited
  "Scan a delimited form (or string) starting at opening delimiter/quote index."
  [s start line]
  (let [n (count s)]
    (loop [i start
           depth 0
           line line
           mode :code
           esc? false]
      (if (>= i n)
        [n line]
        (let [c (.charAt s i)
              nl? (= c \newline)
              next-line (if nl? (inc line) line)]
          (if (= mode :string)
            (cond
              esc? (recur (inc i) depth next-line :string false)
              (= c \\) (recur (inc i) depth next-line :string true)
              (= c \") (recur (inc i) depth next-line :code false)
              :else (recur (inc i) depth next-line :string false))
            (cond
              (= c \") (recur (inc i) depth next-line :string false)
              (= c \;) (let [j (str/index-of s "\n" i)]
                         (recur (if j j n) depth next-line :code false))
              (= c \\) (let [j (min n (+ i 2))]
                         (recur j
                                depth
                                (if (and (< (inc i) n)
                                         (= \newline (.charAt s (inc i))))
                                  next-line
                                  line)
                                :code
                                false))
              (contains? #{\{ \[ \(} c)
              (recur (inc i) (inc depth) next-line :code false)
              (contains? #{\} \] \)} c)
              (if (= depth 1)
                [(inc i) next-line]
                (recur (inc i) (dec depth) next-line :code false))
              :else (recur (inc i) depth next-line :code false))))))))

(defn scan-atom [s start line]
  (let [n (count s)]
    (loop [i start line line]
      (if (>= i n)
        [n line]
        (let [c (.charAt s i)]
          (cond
            (or (Character/isWhitespace c)
                (= c \,)
                (= c \;)
                (contains? #{\) \] \}} c))
            (if (= i start)
              [(inc i) line]
              [i line])

            (= c \\)
            (let [j (min n (+ i 2))]
              (recur j
                     (if (and (< (inc i) n)
                              (= \newline (.charAt s (inc i))))
                       (inc line)
                       line)))

            :else (recur (inc i) (if (= c \newline) (inc line) line))))))))

(defn scan-any [s i line]
  (let [n (count s)
        c (.charAt s i)
        nc (when (< (inc i) n) (.charAt s (inc i)))]
    (cond
      (and (= c \#) (= nc \")) (scan-delimited s (inc i) line)
      (and (= c \#) (contains? #{\{ \(} nc)) (scan-delimited s (inc i) line)
      (and (= c \#) (= nc \?))
      (let [j (if (and (< (+ i 2) n) (= \@ (.charAt s (+ i 2))))
                (+ i 3)
                (+ i 2))
            open (when (< j n) (.charAt s j))]
        (if (and open (contains? #{\{ \[ \( \"} open))
          (scan-delimited s j line)
          (scan-atom s i line)))
      (contains? #{\{ \[ \( \"} c) (scan-delimited s i line)
      :else (scan-atom s i line))))

(defn form-spans
  "Top-level reader forms with 1-based inclusive line ranges."
  [s]
  (let [n (count s)]
    (loop [i 0
           line 1
           spans []]
      (if (>= i n)
        spans
        (let [[i line] (skip-trivia s i line)]
          (if (>= i n)
            spans
            (if (and (= \# (.charAt s i))
                     (< (inc i) n)
                     (= \_ (.charAt s (inc i))))
              (let [[j l] (skip-trivia s (+ i 2) line)
                    [e l2] (if (>= j n) [n l] (scan-any s j l))]
                (recur e l2 spans))
              (let [[e l2] (scan-any s i line)]
                (recur e l2
                       (conj spans
                             {:start i :end e :line line :end-line l2}))))))))))

;; ---------------------------------------------------------------------------
;; Form metadata and chunking

(defn parse-form [text]
  (try
    (edamame/parse-string text
                          {:all true
                           :read-cond :allow
                           :features #{:clj :bb}})
    (catch Exception _ nil)))

(defn sym-str [x]
  (when (symbol? x) (name x)))

(defn form-info
  "Extract {:kind :ns :symbol} from a parsed top-level form."
  [form]
  (let [head (when (seq? form) (first form))
        head-kw (when (symbol? head) head)
        nm (when (and head-kw
                      (contains? named-heads head-kw)
                      (> (count form) 1))
             (sym-str (second form)))]
    (cond
      (= head-kw 'ns) {:kind :ns :ns nm :symbol nil}
      nm {:kind :def :ns nil :symbol nm}
      :else {:kind :other :ns nil :symbol nil})))

(defn protocol-methods [form]
  (when (and (seq? form) (= 'defprotocol (first form)))
    (keep (fn [item]
            (when (and (seq? item) (symbol? (first item)))
              (str (first item))))
          (rest form))))

(defn keywords-text [ns-str sym form]
  (let [full-parts (cond-> []
                     ns-str (conj ns-str)
                     sym (conj sym)
                     (protocol-methods form)
                     (into (protocol-methods form)))
        pieces (mapcat #(str/split (str %) #"[^A-Za-z0-9_]+")
                       full-parts)
        parts (->> (concat full-parts pieces)
                   (map str/lower-case)
                   (filter #(>= (count %) 2))
                   distinct)]
    (str/join " " parts)))

(defn explode-long-line
  "Split each source line into segments <= max-chunk-chars, preserving line no."
  [lines line0]
  (vec
   (mapcat
    (fn [[idx text]]
      (let [ln (+ line0 idx)
            len (count text)]
        (if (<= len max-chunk-chars)
          [{:line ln :text text}]
          (for [start (range 0 len max-chunk-chars)]
            {:line ln :text (subs text start (min len (+ start max-chunk-chars)))}))))
    (map-indexed vector lines))))

(defn chunkify [segments]
  {:text (str/join "\n" (map :text segments))
   :line-start (:line (first segments))
   :line-end (:line (peek segments))})

(defn group-segments [segments]
  (loop [segs segments
         cur []
         cur-chars 0
         acc []]
    (if (empty? segs)
      (if (seq cur)
        (conj acc (chunkify cur))
        acc)
      (let [{:keys [line text]} (first segs)
            add-chars (inc (count text))
            line-span (when (seq cur)
                        (- (:line (peek cur)) (:line (first cur))))]
        (if (and (seq cur)
                 (or (>= (inc line-span) max-chunk-lines)
                     (> (+ cur-chars add-chars) max-chunk-chars)))
          (recur (rest segs) [{:line line :text text}] add-chars
                 (conj acc (chunkify cur)))
          (recur (rest segs)
                 (conj cur {:line line :text text})
                 (+ cur-chars add-chars)
                 acc))))))

(defn split-chunks [text line0]
  (-> text
      str/split-lines
      (explode-long-line line0)
      group-segments))

(defn file-chunks
  "Parse a file's text into indexable chunk maps."
  [text]
  (let [spans (form-spans text)]
    (if (empty? spans)
      []
      (loop [spans spans
             current-ns nil
             chunks []]
        (if (empty? spans)
          chunks
          (let [{:keys [start end line]} (first spans)
                form-text (subs text start end)
                form (parse-form form-text)
                info (form-info form)
                eff-ns (or (:ns info) current-ns)
                sym (:symbol info)
                kw-text (keywords-text eff-ns sym form)
                pieces (split-chunks form-text line)
                chunks (reduce
                        (fn [acc {:keys [text line-start line-end]}]
                          (conj acc
                                {:file_path nil
                                 :ns (or eff-ns "")
                                 :symbol_name (or sym "")
                                 :keywords kw-text
                                 :line_start line-start
                                 :line_end line-end
                                 :code text}))
                        chunks
                        pieces)]
            (recur (rest spans) eff-ns chunks)))))))

;; ---------------------------------------------------------------------------
;; Indexing

(defn ensure-rag-dir! [root]
  (let [dir (fs/path root ".rag")]
    (fs/create-dirs dir)
    (let [gi (fs/path dir ".gitignore")]
      (when-not (fs/exists? gi)
        (spit (str gi) "*\n")))))

(defn init-db! [db]
  (sqlite-json db (str "PRAGMA journal_mode=WAL;\n" schema-sql)))

(defn file-rows [db]
  (->> (sqlite-json db "SELECT path, mtime, size FROM files;")
       (into {} (map (fn [{:strs [path mtime size]}]
                       [path {:mtime mtime :size size}])))))

(defn chunk-sql [file chunks]
  (let [rows (map (fn [{:keys [ns symbol_name keywords line_start line_end code]}]
                    (str "("
                         (sql-str file) ", "
                         (sql-str ns) ", "
                         (sql-str symbol_name) ", "
                         (sql-str keywords) ", "
                         line_start ", "
                         line_end ", "
                         (sql-str code) ")"))
                  chunks)]
    (str "DELETE FROM code_chunks WHERE file_path = " (sql-str file) ";\n"
         (when (seq rows)
           (str "INSERT INTO code_chunks\n"
                "  (file_path, ns, symbol_name, keywords, line_start, line_end, code)\n"
                "VALUES\n" (str/join ",\n" rows) ";\n")))))

(defn build-index-sql [root files existing {:keys [force]}]
  (let [{:keys [changed skipped]}
        (reduce
         (fn [acc rel]
           (let [abs (fs/path root rel)
                 mtime (-> (fs/last-modified-time abs) (.toMillis))
                 size (fs/size abs)
                 prev (get existing rel)
                 stale? (or force
                            (not= (:mtime prev) mtime)
                            (not= (:size prev) size))]
             (if stale?
               (-> acc
                   (update :changed conj {:rel rel :mtime mtime :size size}))
               (update acc :skipped inc))))
         {:changed [] :skipped 0}
         files)
        scanned (set files)
        pruned (vec (remove scanned (keys existing)))]
    (if (and (empty? changed) (empty? pruned))
      {:sql nil :changed 0 :skipped skipped :pruned 0 :chunks 0}
      (let [parts (atom ["BEGIN;\n"])
            chunk-count (volatile! 0)]
        (doseq [{:keys [rel mtime size]} changed]
          (let [text (slurp (str (fs/path root rel)))
                chunks (mapv #(assoc % :file_path rel) (file-chunks text))]
            (vswap! chunk-count + (count chunks))
            (swap! parts conj (chunk-sql rel chunks))
            (swap! parts conj
                   (str "INSERT INTO files (path, mtime, size) VALUES ("
                        (sql-str rel) ", " mtime ", " size ")\n"
                        "ON CONFLICT(path) DO UPDATE SET "
                        "mtime = excluded.mtime, size = excluded.size;\n"))))
        (doseq [rel pruned]
          (swap! parts conj (str "DELETE FROM code_chunks WHERE file_path = " (sql-str rel) ";\n"))
          (swap! parts conj (str "DELETE FROM files WHERE path = " (sql-str rel) ";\n")))
        (swap! parts conj "COMMIT;\n")
        {:sql (apply str @parts)
         :changed (count changed)
         :skipped skipped
         :pruned (count pruned)
         :chunks @chunk-count}))))

(defn index-root! [root opts]
  (let [db (db-path root)]
    (ensure-rag-dir! root)
    (init-db! db)
    (let [files (list-files root)
          existing (file-rows db)
          plan (build-index-sql root files existing opts)]
      (when (:sql plan)
        (sqlite-json db (:sql plan)))
      (assoc plan :files (count files)))))

;; ---------------------------------------------------------------------------
;; Query sanitisation + retrieval

(defn query-terms [q]
  (let [raw (re-seq #"[A-Za-z0-9_][A-Za-z0-9_!?./-]*" (str q))
        full (->> raw
                  (map #(str/lower-case %))
                  (remove stop-words)
                  (filter #(>= (count %) 2))
                  (distinct))]
    full))

(defn expand-terms [terms]
  (let [sub (mapcat #(str/split % #"[^a-z0-9_]+") terms)
        all (->> (concat terms sub)
                 (filter #(>= (count %) 2))
                 distinct
                 (take max-fts-terms))]
    all))

(defn fts-query [q]
  (let [terms (take max-query-terms (query-terms q))
        expanded (expand-terms terms)]
    (when (seq expanded)
      (str/join " OR "
                (map (fn [t]
                       (str "\"" (str/replace t "\"" "\"\"") "\"*"))
                     expanded)))))

(defn search-chunks [db fts-expr k]
  (let [sql (str
             "SELECT file_path, ns, symbol_name, line_start, line_end, code\n"
             "FROM code_chunks\n"
             "WHERE code_chunks MATCH " (sql-str fts-expr) "\n"
             "ORDER BY bm25(code_chunks, " bm25-weights ")\n"
             "LIMIT " (long k) ";\n")]
    (sqlite-json db sql)))

(defn format-context [hits]
  (str/join
   "\n\n"
   (map-indexed
    (fn [i {:strs [file_path ns symbol_name line_start line_end code]}]
      (str "[Snippet " (inc i) "] "
           file_path ":" line_start "-" line_end
           (when (seq ns) (str "  ns=" ns))
           (when (seq symbol_name) (str "  symbol=" symbol_name))
           "\n```clojure\n" code "\n```"))
    hits)))

(defn parse-k [opts]
  (let [k (:k opts)]
    (cond
      (nil? k) 5
      (re-matches #"\d+" (str k)) (max 1 (min 20 (Long/parseLong (str k))))
      :else (throw (ex-info "--k must be a positive integer" {:k k})))))

;; ---------------------------------------------------------------------------
;; LLM call

(defn endpoint-host [url]
  (let [m (re-find #"^[A-Za-z][A-Za-z0-9+.-]*://(?:\[([^\]]+)\]|([^/:?#]+))" (str url))]
    (or (second m) (nth m 2))))

(defn local-host? [host]
  (contains? #{"localhost" "127.0.0.1" "::1" "0.0.0.0"} host))

(defn endpoint-config [opts]
  (let [url (or (:endpoint opts) (System/getenv "RAG_ENDPOINT") default-endpoint)
        model (or (:model opts) (System/getenv "RAG_MODEL") default-model)
        host (endpoint-host url)]
    (when-not host
      (throw (ex-info "Invalid endpoint URL" {:url url})))
    (when (and (not (local-host? host)) (not (:allow-remote opts)))
      (throw (ex-info
              (str "Refusing remote endpoint host '" host "' without --allow-remote "
                   "(code snippets would leave this machine).")
              {:url url})))
    {:url url :model model}))

(defn system-prompt [context]
  (str "You answer questions about a Clojure codebase using ONLY the snippets below.\n"
       "Cite every claim with path:line-range from the snippet header.\n"
       "If the snippets are insufficient, say so plainly; do not invent code.\n\n"
       "Snippets:\n"
       context))

(defn ask-llm [endpoint model query context]
  (let [payload {:model model
                 :temperature 0.2
                 :max_tokens 512
                 :messages [{:role "system" :content (system-prompt context)}
                            {:role "user" :content query}]}
        headers (cond-> {"content-type" "application/json"}
                  (System/getenv "RAG_API_KEY")
                  (assoc "authorization"
                         (str "Bearer " (System/getenv "RAG_API_KEY"))))]
    (try
      (let [resp (http/post (:url endpoint)
                            {:headers headers
                             :body (json/generate-string payload)
                             :timeout 120000})]
        (when-not (<= 200 (:status resp) 299)
          (throw (ex-info "Endpoint returned error"
                          {:status (:status resp) :body (:body resp)})))
        (let [parsed (json/parse-string (:body resp) true)
              content (get-in parsed [:choices 0 :message :content])]
          (when-not (seq content)
            (throw (ex-info "Endpoint response missing choices[0].message.content"
                            {:body (:body resp)})))
          content))
      (catch Exception e
        (throw (ex-info
                (str "LLM request failed: " (.getMessage e)
                     "\nStart a local server, e.g.:\n"
                     "  ~/.local/bin/llama-server -m \"$MODEL_PATH\" "
                     "-c 4096 -t 6 --port 8080 -ngl 0")
                {:cause (.getMessage e)}))))))

;; ---------------------------------------------------------------------------
;; Commands

(defn cmd-index [opts]
  (let [root (project-root opts)
        res (index-root! root opts)]
    (println (format "indexed: %d files, %d chunks; skipped: %d; pruned: %d"
                     (:changed res) (:chunks res) (:skipped res) (:pruned res)))
    (println (format "index: %s (.rag/ gitignored)" (db-path root)))))

(defn ensure-index! [root opts]
  (when-not (:no-index opts)
    (index-root! root (assoc opts :quiet true))))

(defn cmd-search [opts]
  (let [root (project-root opts)
        query (or (:query opts) "")]
    (ensure-index! root opts)
    (let [fts (fts-query query)]
      (if-not fts
        (do (println "No searchable terms in query.") (System/exit 2))
        (let [hits (search-chunks (db-path root) fts (parse-k opts))]
          (if (empty? hits)
            (println "No matching chunks.")
            (doseq [{:strs [file_path ns symbol_name line_start line_end code]} hits]
              (println (str "=== " file_path ":" line_start "-" line_end
                            (when (seq ns) (str "  ns=" ns))
                            (when (seq symbol_name) (str "  symbol=" symbol_name))))
              (println code)
              (println))))))))

(defn cmd-ask [opts]
  (let [root (project-root opts)
        query (or (:query opts) "")]
    (when (str/blank? query)
      (println "Missing --query")
      (System/exit 2))
    (ensure-index! root opts)
    (let [endpoint (endpoint-config opts)]
      (if-not (seq (query-terms query))
        (do (println "No searchable terms in query.") (System/exit 2))
        (let [fts (fts-query query)
              hits (search-chunks (db-path root) fts (parse-k opts))]
          (if (empty? hits)
            (println "No matching chunks in index. Run `index` or rephrase.")
            (do
              (println (str "Sources: "
                            (str/join ", "
                                      (map (fn [{:strs [file_path line_start line_end]}]
                                             (str file_path ":" line_start "-" line_end))
                                           hits))))
              (println "---")
              (println (ask-llm endpoint (:model endpoint) query (format-context hits))))))))))

(defn usage []
  (println "Usage:
  bb rag.bb index  [--root DIR] [--force]
  bb rag.bb search [--root DIR] --query \"...\" [--k 5] [--no-index]
  bb rag.bb ask    [--root DIR] --query \"...\" [--k 5] [--no-index]
                   [--endpoint URL] [--model NAME] [--allow-remote]"))

(defn -main [& args]
  (let [opts (parse-args args)]
    (try
      (case (:cmd opts)
        "index" (cmd-index opts)
        "search" (cmd-search opts)
        "ask" (cmd-ask opts)
        (usage))
      (catch Exception e
        (binding [*out* *err*]
          (println (str "error: " (or (.getMessage e) (str (class e)))))
          (when-let [data (ex-data e)]
            (when (contains? data :err) (println (:err data))))
          (when-let [c (.getCause e)]
            (println (str "cause: " (or (.getMessage c) (str (class c)))))))
        (System/exit 1)))
    (shutdown-agents)))

(apply -main *command-line-args*)
