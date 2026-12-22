#!/usr/bin/env bb
;; Print machine specifications as Markdown.
;; Usage: bb machine.bb > MACHINE.md

(require '[babashka.fs :as fs]
         '[babashka.process :as proc]
         '[clojure.string :as str])

(defn run-capture
  "Run a command and return trimmed combined stdout+stderr, or nil if unavailable."
  [args]
  (try
    (let [res (apply proc/shell {:out :string :err :string :continue true} args)]
      (some-> (str (:out res) (:err res))
              str/trim
              not-empty))
    ;; binary may not be installed
    (catch Exception _ nil)))

(defn first-line [s]
  (some-> s str/split-lines first str/trim))

(defn parse-os-release []
  (->> (str/split-lines (slurp "/etc/os-release"))
       (keep (fn [line]
               (when-let [[_ k v] (re-matches #"([A-Z_]+)=(.*)" line)]
                 [(keyword k) (str/replace v #"^\"|\"$" "")])))
       (into {})))

(defn parse-lscpu []
  (->> (str/split-lines (or (run-capture ["lscpu"]) ""))
       (keep (fn [line]
               (when-let [[_ k v] (re-matches #"([^:]+):\s*(.*)" line)]
                 [(str/trim k) (str/trim v)])))
       (into {})))

(defn parse-meminfo []
  (->> (str/split-lines (slurp "/proc/meminfo"))
       (keep (fn [line]
               (when-let [[_ k kb] (re-matches #"(\w+):\s+(\d+)\s+kB" line)]
                 [(keyword k) (parse-long kb)])))
       (into {})))

(defn kb->gib [kb]
  (format "%.1f GiB" (/ kb 1048576.0)))

(defn bytes->gib [bytes]
  (format "%.1f GiB" (/ bytes 1073741824.0)))

(defn root-fs-usage []
  (let [[_ row] (str/split-lines
                 (run-capture ["df" "-h" "--output=source,size,used,avail,pcent,target" "/"]))
        cols ["Filesystem" "Size" "Used" "Avail" "Use%" "Mounted on"]]
    (zipmap cols (str/split (str/trim row) #"\s+"))))

(defn llama-bins []
  (->> ["llama-cli" "llama-server"]
       (map #(fs/path (fs/home) ".local/bin" %))
       (filter fs/executable?)
       (map str)
       (str/join ", ")))

(defn toolchain []
  [["Babashka" (or (run-capture ["bb" "--version"]) "not found")]
   ["Clojure CLI" (or (run-capture ["clojure" "--version"]) "not found")]
   ["OpenJDK" (or (some-> (run-capture ["java" "-version"]) first-line) "not found")]
   ["llama.cpp" (let [bins (llama-bins)]
                  (if (seq bins) bins "not found"))]
   ["Emacs" (or (some-> (run-capture ["emacs" "--version"]) first-line) "not found")]
   ["tmux" (or (run-capture ["tmux" "-V"]) "not found")]])

(defn list-models []
  (let [dir (fs/path (fs/home) "models")]
    (if (fs/directory? dir)
      (->> (fs/glob dir "*.gguf")
           (map (fn [p] [(fs/file-name p) (bytes->gib (fs/size p))]))
           (sort-by first)
           vec)
      [])))

(defn print-table [headers rows]
  (println (str "| " (str/join " | " headers) " |"))
  (println (str "|" (str/join "|" (repeat (count headers) "---")) "|"))
  (doseq [row rows]
    (println (str "| " (str/join " | " row) " |")))
  (println))

(defn print-specs []
  (let [os (parse-os-release)
        cpu (parse-lscpu)
        mem (parse-meminfo)
        usage (root-fs-usage)
        host (str/trim (slurp "/proc/sys/kernel/hostname"))
        swap-kb (:SwapTotal mem 0)]
    (println "# Machine Specifications")
    (println)
    (println (str "- Hostname: `" host "`"))
    (println (str "- Generated: " (java.time.LocalDate/now)))
    (println)
    (println "## OS & Kernel")
    (print-table ["Field" "Value"]
                 [["OS" (:PRETTY_NAME os "unknown")]
                  ["Kernel" (or (run-capture ["uname" "-srm"]) "unknown")]])
    (println "## CPU")
    (print-table ["Field" "Value"]
                 [["Model" (get cpu "Model name" "unknown")]
                  ["Logical CPUs" (get cpu "CPU(s)" "unknown")]
                  ["Threads per core" (get cpu "Thread(s) per core" "unknown")]
                  ["Cores per socket" (get cpu "Core(s) per socket" "unknown")]
                  ["L1d cache" (get cpu "L1d cache" "unknown")]
                  ["L1i cache" (get cpu "L1i cache" "unknown")]
                  ["L2 cache" (get cpu "L2 cache" "unknown")]
                  ["L3 cache" (get cpu "L3 cache" "unknown")]])
    (println "## Memory")
    (print-table ["Field" "Value"]
                 [["Total RAM" (kb->gib (:MemTotal mem 0))]
                  ["Available" (kb->gib (:MemAvailable mem 0))]
                  ["Swap" (if (zero? swap-kb) "none" (kb->gib swap-kb))]])
    (println "## Storage")
    (print-table ["Filesystem" "Size" "Used" "Avail" "Use%" "Mounted on"]
                 [[(get usage "Filesystem" "unknown")
                   (get usage "Size" "unknown")
                   (get usage "Used" "unknown")
                   (get usage "Avail" "unknown")
                   (get usage "Use%" "unknown")
                   (get usage "Mounted on" "unknown")]])
    (println "## Toolchain")
    (print-table ["Tool" "Version / Path"] (toolchain))
    (println "## Local LLM Models")
    (let [models (list-models)]
      (if (seq models)
        (print-table ["File" "Size"] models)
        (println "No models found in `~/models`.")))))

(print-specs)
