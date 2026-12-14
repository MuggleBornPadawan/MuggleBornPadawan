;; =============================================================================
;; scratch.clj — Disposable REPL Workspace
;; =============================================================================
;; Best Practices:
;; 1. Location: Keep at project root or `dev/scratch.clj` (under a `:dev` alias).
;;    NEVER place under `src/` or `test/`, or AOT, uberjars, and test runners will load it.
;; 2. Gitignore: Add `scratch*.clj` to your global git excludes (`core.excludesfile`),
;;    not per-repo `.gitignore`, to avoid leaking tokens or large payloads.
;; 3. Hygiene: Never depend on `scratch.clj` from `src/` or `test/`.
;; 4. Lifecycle: Promote verified code to `src/`, assertions to `test/`, and concise
;;    usage snippets to in-file `(comment ...)` blocks; prune this file regularly.
;;
;; Index (search `;;; <N>.`, `M-s o ^;;; `, or `consult-outline`; prune unused sections):
;;   Top-Level Helpers: sample-events, summarize-events, read-nonblank-lines,
;;                      make-tap-sink, spy
;;   1. Data, Schemas & Payload Inspection
;;   2. Cross-Namespace Wiring, Live System & Concurrency Probes
;;   3. External I/O, Files, HTTP, Shell & DB Dry-Runs
;;   4. Library, Macro, Time & REPL Introspection
;;   5. Debugging, Stubbing & `tap>` Capture
;;   6. Performance, Reflection & Heap Checks
;;   7. Codegen, Test Drafting & Promotion Gate
;;   8. Remote Machine Orchestration
;;
;; Emacs Navigation:
;;   - `C-s ;;; 4.`         jump directly to section 4 via `isearch`
;;   - `M-s o ^;;; `        open clickable `*Occur*` index of all headings
;;   - `consult-outline`    fuzzy-jump headings (if Consult is configured)
;;   - `outline-minor-mode` fold/step (`C-c @ C-t` / `C-c @ C-n` on `;;;`)
;;   - `M-x imenu` (`M-g i`) jump to helpers; add `^;;;+ \\(.+\\)$` to
;;                          `imenu-generic-expression` to list headings too
;; =============================================================================

;; Always declare `(ns scratch ...)` so clj-kondo and clojure-lsp resolve aliases.
;; Use `:as` or explicit `:refer [...]`; avoid `:use` and `:refer :all`.
;; Keep top-level `:require` and `:import` forms compatible with your active
;; runtime (`bb` vs JVM `deps.edn`); keep external template deps out of `ns`.
(ns scratch
  (:require
   [clojure.data :as data]
   [clojure.edn :as edn]
   [clojure.java.io :as io]
   [clojure.pprint :as pp]
   [clojure.repl :as repl]
   [clojure.string :as str]
   [clojure.test :as t]
   [clojure.walk :as walk])
  (:import
   [java.time Duration Instant ZoneId ZonedDateTime]))

;; -----------------------------------------------------------------------------
;;; Top-Level Rules: Pure Helpers & Inert Fixtures Only
;; -----------------------------------------------------------------------------
;; Keep top-level forms side-effect-free so `load-file` or editor eval-buffer
;; never triggers network calls, DB writes, or background threads.
;; Prefer passing explicit arguments over stale top-level `def` state, which
;; hides missing requires and broken signatures in real namespaces.

(def sample-events
  "Inert fixture literal kept here instead of cluttering `src/`."
  [{:id 1 :kind :signup :user {:plan :pro :active? true} :ms 42}
   {:id 2 :kind :login :user {:plan :free :active? true} :ms 11}
   {:id 3 :kind :signup :user {:plan :pro :active? false} :ms 88}])

(defn summarize-events
  "Demonstrates idiomatic destructuring, `(seq xs)` checks, and pipelines
  instead of manual `loop`/`recur` or repeated `get` calls."
  [events]
  (when (seq events)
    (->> events
         (filter (comp :active? :user))
         (map (fn [{:keys [kind ms user]}]
                {:kind kind :plan (:plan user) :ms ms}))
         (reduce (fn [acc {:keys [plan ms]}]
                   (-> acc
                       (update-in [plan :count] (fnil inc 0))
                       (update-in [plan :total-ms] (fnil + 0) ms)))
                 {}))))

(defn read-nonblank-lines
  "Reads a file eagerly inside `with-open` so lazy seqs never escape closed
  handles. Returns an explicit error map instead of swallowing exceptions."
  [path]
  (try
    (with-open [rdr (io/reader path)]
      {:ok (->> (line-seq rdr)
                (remove str/blank?)
                (into []))})
    (catch Exception e
      {:error (ex-message e)
       :path path
       :data (ex-data e)})))

(defn make-tap-sink
  "Creates an isolated `tap>` capture sink without polluting top-level state
  with global `(def state (atom ...))`."
  []
  (let [entries (atom [])
        handler (fn [v] (swap! entries conj v))]
    {:entries entries
     :start! (fn [] (add-tap handler))
     :stop! (fn [] (remove-tap handler))}))

(defn spy
  "Passes `x` through unchanged while sending `{:spy label :value x}` to `tap>`.
  Works directly in `->>` threads; wrap as `#(spy :label %)` in `->`."
  [label x]
  (tap> {:spy label :value x})
  x)

;; =============================================================================
;;; Interactive Probes — Wrap ALL Experiments in `(comment ...)`
;; =============================================================================
;; Evaluate individual runnable forms from your editor REPL.
;; Lines starting with `;;` inside `(comment ...)` are runtime- or
;; library-specific templates: uncomment only when those deps are on classpath.
;; Prune unused template sections and stale probes for active project work.

;;; 1. Data, Schemas & Payload Inspection --------------------------------------
(comment
  ;; Structural diffing during debugging: [only-a only-b both]
  (let [expected {:a 1 :b {:x 10 :y 20}}
        actual   {:a 1 :b {:x 10 :y 99} :extra true}]
    (data/diff expected actual))

  ;; Safe EDN round-trip check
  (-> (pr-str sample-events)
      (edn/read-string)
      (= sample-events))

  ;; Pretty-print nested maps and wide row tables cleanly
  (pp/pprint (first sample-events))
  (pp/print-table [:id :kind :ms] sample-events)

  ;; Step through transformations on sample payloads
  (summarize-events sample-events)

  ;; Transducers & eduction: single-pass composition without intermediate seqs
  (let [xf (comp (filter (comp :active? :user))
                 (map :ms))]
    {:total-ms (transduce xf + 0 sample-events)
     :preview (into [] (eduction xf sample-events))})

  ;; Walk nested keys to inspect schema shape
  (walk/postwalk
   (fn [x]
     (if (map? x)
       (into {} (map (fn [[k v]] [k (if (coll? v) v (type v))]) x))
       x))
   (first sample-events))

  ;; Schema validation template (Malli / clojure.spec.alpha):
  ;; (require '[malli.core :as m])
  ;; (m/explain [:map [:id pos-int?]] {:id -1})
  ;; (require '[clojure.spec.alpha :as s])
  ;; (s/explain-data ::event (first sample-events))
  )

;;; 2. Cross-Namespace Wiring, Live System & Concurrency Probes ----------------
(comment
  ;; Require target project namespaces only when probing them interactively,
  ;; or add them to `(ns scratch ...)` while actively debugging.
  ;; Pass explicit values rather than relying on `def`d globals in this file.
  ;;
  ;; Concurrency probe: use `future` + bounded `deref` timeout and cancel on
  ;; timeout so slow or stuck background work does not leak threads.
  (let [worker (future
                 (Thread/sleep 10)
                 (summarize-events sample-events))
        result (deref worker 500 :timeout)]
    (when (= :timeout result)
      (future-cancel worker))
    {:result result
     :cancelled? (future-cancelled? worker)})

  ;; Local dev lifecycle templates (put shared setup in `dev/user.clj`; use
  ;; `scratch.clj` for personal port/config overrides or isolated restarts):
  ;; (require '[integrant.repl :as ig-repl]
  ;;          '[integrant.repl.state :as ig-state])
  ;; (ig-repl/go)
  ;; (keys ig-state/system)
  ;; (ig-repl/reset)
  ;; (ig-repl/halt)
  ;;
  ;; Non-blocking embedded HTTP server start/stop (`ring-jetty-adapter`):
  ;; Keep a reference (`*1` right after eval or a temp REPL var) so you can
  ;; call `(.stop *1)` later to free port 8080 without killing the REPL:
  ;; (require '[ring.adapter.jetty :as jetty])
  ;; (jetty/run-jetty app {:port 8080 :join? false})
  ;;
  ;; Synthetic Ring request probe (test handlers/middleware without HTTP server):
  ;; (app {:request-method :get
  ;;       :uri "/api/health"
  ;;       :headers {"accept" "application/json"}})
  ;;
  ;; Clean namespace reload template (JVM `tools.namespace`):
  ;; Placing `scratch.clj` under `dev/` causes `refresh` to reload and clear
  ;; scratch state; keep it at project root (outside `:paths`) to avoid resets.
  ;; (require '[clojure.tools.namespace.repl :as tnr])
  ;; (tnr/refresh)
  )

;;; 3. External I/O, Files, HTTP, Shell & DB Dry-Runs --------------------------
(comment
  ;; Safe file read (eager realization via `read-nonblank-lines`)
  (-> (read-nonblank-lines "scratch.clj")
      (update :ok #(vec (take 5 %))))

  ;; Regex & text extraction on raw pasted logs or CSV snippets
  (let [raw-log "2026-12-09 level=WARN user=42 msg=retry\n2026-12-09 level=ERROR user=99 msg=timeout"]
    (->> (str/split-lines raw-log)
         (keep #(re-find #"level=(\w+)\s+user=(\d+)\s+msg=(\S+)" %))
         (map (fn [[_ level user msg]]
                {:level level :user (parse-long user) :msg msg}))))

  ;; NEVER hardcode secrets in `scratch.clj`; read from env even in gitignored files.
  ;; (def api-token (System/getenv "API_TOKEN"))
  ;;
  ;; Babashka HTTP + JSON probe (`bb` built-ins; use `hato`/`jsonista` on JVM):
  ;; (require '[babashka.http-client :as http]
  ;;          '[cheshire.core :as json])
  ;; (-> (http/get "https://httpbin.org/json"
  ;;               {:headers {"Authorization" (str "Bearer " (System/getenv "API_TOKEN"))}})
  ;;     :body
  ;;     (json/parse-string true))
  ;;
  ;; Babashka shell/CLI probe (`bb` built-in; use `clojure.java.shell/sh` on JVM):
  ;; (require '[babashka.process :as ps])
  ;; (-> (ps/shell {:out :string :continue true} "git status --short")
  ;;     (select-keys [:exit :out :err]))
  ;;
  ;; Read-only inspection query (`next.jdbc` on JVM; `pod.babashka/sqlite` on `bb`):
  ;; (require '[next.jdbc :as jdbc]
  ;;          '[next.jdbc.result-set :as rs])
  ;; (->> (jdbc/execute! ds
  ;;                     ["SELECT id, plan, active FROM users ORDER BY id DESC LIMIT 20"]
  ;;                     {:builder-fn rs/as-unqualified-lower-maps})
  ;;      (pp/print-table [:id :plan :active]))
  ;;
  ;; Safe DB dry-run & chunked backfill template (`next.jdbc`, PostgreSQL `ANY(?)`):
  ;; Default `dry-run?` to true; `.setRollbackOnly` reverts SQL only (not
  ;; sequences or external I/O), and single-tx locks rows across batches.
  ;; (let [dry-run? true
  ;;       ids (range 1 251)]
  ;;   (jdbc/with-transaction [tx ds]
  ;;     (when dry-run? (.setRollbackOnly tx))
  ;;     {:dry-run? dry-run?
  ;;      :batches (mapv (fn [chunk]
  ;;                       (jdbc/execute-one!
  ;;                        tx
  ;;                        ["UPDATE users SET active = true WHERE id = ANY(?)"
  ;;                         (into-array Long chunk)]))
  ;;                     (partition-all 100 ids))}))
  )

;;; 4. Library, Macro, Time & REPL Introspection -------------------------------
(comment
  ;; Built-in REPL introspection without leaving your scratch buffer
  (repl/doc summarize-events)
  (repl/apropos "summarize")
  (repl/dir scratch)
  ;; `repl/source` reads classpath `.clj` files (JVM deps or `:paths` sources);
  ;; calling it on built-in `bb` vars triggers a `babashka/ffi` fetch and fails:
  ;; (repl/source filter)

  ;; Inspect macro expansion before debugging weird compile errors
  (macroexpand-1 '(-> {:a 1} (assoc :b 2) (update :a inc)))
  (walk/macroexpand-all '(when (seq [1 2]) :ok))

  ;; Date, timezone & duration edge-case checks (`java.time` in both `bb` & JVM)
  (let [start (Instant/parse "2026-12-09T10:00:00Z")
        end   (Instant/parse "2026-12-09T12:30:00Z")
        ist   (ZonedDateTime/ofInstant start (ZoneId/of "Asia/Kolkata"))]
    {:minutes (.toMinutes (Duration/between start end))
     :ist-iso (str ist)})

  ;; JVM-only examples (uncomment on a JVM REPL; unavailable in plain `bb`):
  ;; (require '[clojure.reflect :as reflect])
  ;; (->> (reflect/reflect java.time.Instant) :members (map :name) distinct sort)
  ;;
  ;; Clojure 1.12+ hot-loading temporary dependencies without editing `deps.edn`:
  ;; (require '[clojure.repl.deps :as deps])
  ;; (deps/add-libs '{criterium/criterium {:mvn/version "0.4.6"}})
  )

;;; 5. Debugging, Stubbing & `tap>` Capture ------------------------------------
(comment
  ;; Scoped `tap>` sink: `tap>` dispatches asynchronously, so let it flush
  ;; before calling `stop!` in `finally` to avoid missing events or leaking taps.
  (let [{:keys [entries start! stop!]} (make-tap-sink)]
    (start!)
    (try
      (tap> {:event :probe :data (summarize-events sample-events)})
      (Thread/sleep 50)
      @entries
      (finally
        (stop!))))

  ;; Pipeline pass-through spy (requires an active `tap>` sink; use directly
  ;; in `->>` or wrap as `#(spy :label %)` inside `->`)
  (let [{:keys [entries start! stop!]} (make-tap-sink)]
    (start!)
    (try
      (let [res (->> sample-events
                     (filter (comp :active? :user))
                     (spy :active-events)
                     count)]
        (Thread/sleep 50)
        {:count res :tapped @entries})
      (finally
        (stop!))))

  ;; Temporary var stubbing with `with-redefs`: never combine with `future`s
  ;; or concurrent threads because root bindings mutate globally.
  (with-redefs [summarize-events (constantly {:stubbed true})]
    (summarize-events sample-events))

  ;; Dissect structured exceptions
  (try
    (throw (ex-info "Invalid payload" {:id 3 :reason :inactive}))
    (catch Exception e
      {:message (ex-message e)
       :data (ex-data e)
       :map (Throwable->map e)}))

  ;; Runtime instrumentation, local capture & visual inspectors (JVM templates):
  ;; Capture local bindings inside functions (`vvvvalvalval/scope-capture`):
  ;; (require '[sc.api :as sc])
  ;; (sc/spy)
  ;; Pair `instrument` with `unstrument` so global var checks do not linger.
  ;; (require '[clojure.spec.test.alpha :as stest])
  ;; (stest/instrument)
  ;; (stest/unstrument)
  ;; (require '[portal.api :as p])
  ;; (def portal (p/open))
  ;; (add-tap #'p/submit)
  )

;;; 6. Performance, Reflection & Heap Checks -----------------------------------
(comment
  ;; Quick timing (note: `time` includes JIT warmup on JVM; use Criterium for rigor)
  (time (dotimes [_ 1000] (summarize-events sample-events)))

  ;; Coarse heap delta across synthetic batch allocation (`System/gc` clears
  ;; prior garbage first; use `clj-async-profiler` for rigorous heap profiling)
  (do
    (System/gc)
    (let [rt (Runtime/getRuntime)
          before (- (.totalMemory rt) (.freeMemory rt))
          batch (mapv (fn [i] {:id i :label (str "item-" i)}) (range 50000))
          after (- (.totalMemory rt) (.freeMemory rt))]
      {:items (count batch)
       :delta-kb (quot (- after before) 1024)}))

  ;; Check reflection warnings in a candidate snippet on JVM:
  ;; (binding [*warn-on-reflection* true]
  ;;   (eval '(defn fast-len [^String s] (.length s))))
  ;;
  ;; Rigorous JVM micro-benchmarking:
  ;; (require '[criterium.core :as crit])
  ;; (crit/quick-bench (summarize-events sample-events))
  )

;;; 7. Codegen, Test Drafting & Promotion Gate ---------------------------------
(comment
  ;; Throwaway seed/boilerplate generation for one-time copy-paste
  (->> (range 1 4)
       (map #(format "INSERT INTO users (id, plan) VALUES (%d, '%s');"
                     %
                     (if (odd? %) "pro" "free")))
       (str/join "\n"))

  ;; Generator fixture template (`malli.generator` / `test.check`):
  ;; (require '[malli.generator :as mg])
  ;; (mg/sample [:map [:id pos-int?] [:plan [:enum :free :pro]]] {:size 3})

  ;; Prototype assertions here first; once green, move into `test/*_test.clj`.
  ;; Note: bare `(t/is ...)` prints failures to `*out*` and returns `false`
  ;; rather than throwing.
  (let [res (summarize-events sample-events)]
    [(t/is (= {:pro {:count 1 :total-ms 42}
               :free {:count 1 :total-ms 11}}
              res))
     (t/is (nil? (summarize-events [])))
     (t/is (contains? (read-nonblank-lines "missing-file.txt") :error))])

  ;; Run all `deftest`s in a loaded namespace (`clojure.test` in `bb` & JVM):
  (t/run-tests 'scratch)

  ;; Run targeted test vars or project test suites without restarting the JVM
  ;; (`:reload` edited test namespaces first when not using `tools.namespace`):
  ;; (require 'my.app.core-test :reload)
  ;; (t/test-vars [#'my.app.core-test/summarize-events-test])
  ;; (require '[kaocha.repl :as k])
  ;; (k/run 'my.app.core-test)
  ;; (k/run-all)
  ;; CLI fallback: `clojure -M:test` or `bb test`
  )

;;; 8. Remote Machine Orchestration --------------------------------------------
(comment
  ;; Time-bounded parallel host fan-out (5s deref cap per host; chunk large host
  ;; lists with `partition-all` to cap concurrency; replace `:skipped` branch
  ;; with `babashka.process/shell` `"ssh"` when executing).
  (let [dry-run? true
        hosts ["web-1.internal" "web-2.internal"]
        cmd "uptime"
        run-host (fn [host]
                   (future
                     (try
                       (if dry-run?
                         {:host host :status :dry-run :cmd cmd}
                         {:host host :status :skipped})
                       (catch Exception e
                         {:host host :status :error :error (ex-message e)}))))
        tasks (mapv (fn [h] [h (run-host h)]) hosts)]
    (mapv (fn [[host fut]]
            (let [res (deref fut 5000 :timeout)]
              (if (= :timeout res)
                (do (future-cancel fut)
                    {:host host :status :timeout})
                res)))
          tasks))

  ;; Babashka SSH / SCP templates (`BatchMode=yes` skips prompts; `:continue true`
  ;; returns non-zero `:exit` instead of throwing):
  ;; (require '[babashka.process :as ps])
  ;; (ps/shell {:out :string :err :string :continue true}
  ;;           "ssh" "-o" "BatchMode=yes" "-o" "ConnectTimeout=5"
  ;;           "deploy@web-1.internal" "systemctl status app --no-pager")
  ;; (ps/shell "scp" "target/app.jar" "deploy@web-1.internal:/opt/app/")
  ;;
  ;; Remote nREPL rule: bind nREPL to `127.0.0.1` remotely and tunnel via SSH:
  ;; `ssh -N -L 7888:127.0.0.1:7888 deploy@web-1.internal`
  )
