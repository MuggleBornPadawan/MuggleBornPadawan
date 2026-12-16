;; NOTE: Assumes a JVM Clojure REPL (not Babashka).
;; Run all non-interactive demos: (repl-scratch/run-all)
;; Or evaluate individual forms in your editor/REPL.
;;
;; === CIDER (Emacs) Quick-Start for First-Time Users ===
;; 1. Start a REPL:       M-x cider-jack-in (or C-c M-j)
;; 2. Load this file:     C-c C-k  (cider-load-buffer; also runs (run-all))
;; 3. Switch ns in REPL:  C-c M-n  (cider-repl-set-ns -> sets REPL to repl-scratch)
;; 4. Eval at cursor:     C-x C-e  (evals form before point)
;;                        C-c C-c  (evals top-level form around point, e.g. inside (comment ...))
;; 5. Jump to REPL:       C-c C-z  (cider-switch-to-repl-buffer)
;; 6. Docs / Source:      C-c C-d d (cider-doc), C-c C-d s (cider-find-var / source)
(ns repl-scratch
  (:require [clojure.string :as str]
            [clojure.repl :as repl]
            [clojure.pprint :as pp]
            [clojure.set :as cset]
            [clojure.inspector :as insp]
            [clojure.java.javadoc :as jdoc]
            [clojure.java.browse :as browse]
            [clojure.reflect :as reflect]
            [clojure.java.io :as io]))

(defn section [title]
  (println (str "\n=== " title " ===")))

(defn number-summary
  "Computes a summary of the arithmetic properties of a number, as a data structure."
  [n]
  (let [proper-divisors (into (sorted-set)
                              (filter #(zero? (rem n %)) (range 1 n)))
        divisors-sum (apply + proper-divisors)]
    {:n n
     :proper-divisors proper-divisors
     :even? (even? n)
     :prime? (= proper-divisors #{1})
     :perfect-number? (= divisors-sum n)}))

(defn factorial [n]
  (if (zero? n)
    1
    (* n (factorial (dec n)))))

;; 1. Basic Usage
(defn demo-basic-usage []
  (section "1. Basic Usage")
  (println "(+ 2 3) =>" (+ 2 3))
  (println "(factorial 10) =>" (factorial 10))
  (println "str/upper-case =>" (str/upper-case "clojure"))
  (println "cset/union =>" (cset/union #{1 2} #{2 3}))
  (println "cset/intersection =>" (cset/intersection #{1 2} #{2 3})))

;; 2. Documentation & Source Lookup
(defn demo-docs-and-source []
  (section "2. Documentation & Source Lookup")
  (println "--- (repl/doc nil?) ---")
  (repl/doc nil?)
  (println "--- (repl/doc clojure.string/upper-case) ---")
  (repl/doc clojure.string/upper-case)
  (println "--- (repl/source some?) ---")
  (repl/source some?)
  (println "--- (repl/apropos \"union\") ---")
  (println (repl/apropos "union"))
  (println "--- (repl/find-doc \"indexed\") (first 2 matches) ---")
  (repl/find-doc "indexed")
  (println "--- (repl/dir clojure.set) ---")
  (repl/dir clojure.set))

;; 3. Data Visualization & Printing
(defn demo-data-visualization []
  (section "3. Data Visualization & Printing")
  (let [summaries (mapv number-summary [2 5 6 28 42])]
    (println "--- pp/pprint ---")
    (pp/pprint summaries)
    (println "--- pp/print-table ---")
    (pp/print-table summaries)
    (println "--- Truncated output (*print-level* 2, *print-length* 3) ---")
    (binding [*print-level* 2
              *print-length* 3]
      (prn summaries))))

;; 4. Namespaces
(defn demo-namespaces []
  (section "4. Namespaces")
  (println "Current *ns*:" (ns-name *ns*))
  (println "Aliases in repl-scratch:" (keys (ns-aliases *ns*)))
  (println "Public vars in repl-scratch:" (count (ns-publics *ns*)))
  (println "Public vars in clojure.core:" (count (ns-publics 'clojure.core))))

;; 5. Inspecting Mysterious Values (type, ancestors, reflect, io)
(defn demo-reflect-and-io []
  (section "5. Inspecting Mysterious Values (type, ancestors, reflect, io)")
  (with-open [stream (io/input-stream "repl_scratch.clj")]
    (println "type:" (type stream))
    (println "ancestors (first 5):" (take 5 (ancestors (type stream))))
    (println "--- (reflect/reflect stream) (first 5 members) ---")
    (pp/print-table [:name :return-type :parameter-types]
                    (take 5 (:members (reflect/reflect stream))))))

(defn run-all []
  (demo-basic-usage)
  (demo-docs-and-source)
  (demo-data-visualization)
  (demo-namespaces)
  (demo-reflect-and-io)
  (println "\nDone! See the (comment ...) block at the bottom for interactive-only REPL forms."))

;; Run automatically when executed as a script:
(run-all)

;; === Interactive-Only REPL Forms (evaluate one-by-one in a live REPL) ===
(comment
  ;; Recent results & exceptions (only bound in an interactive REPL loop)
  (+ 10 20)
  *1                  ; => 30
  (def last-result *1)
  (/ 1 0)             ; throws ArithmeticException
  (repl/pst *e)       ; prints stack trace of last exception
  (pp/pp)             ; pretty-prints *1

  ;; Persistent print limits in REPL
  (set! *print-level* 3)
  (set! *print-length* 3)

  ;; GUI / Browser tools (JVM only)
  (jdoc/javadoc #"a+")
  (jdoc/javadoc java.util.regex.Pattern)
  (insp/inspect-table (mapv number-summary [2 5 6 28 42]))
  (browse/browse-url "https://clojure.org/guides/repl/introduction")

  ;; Switching & creating namespaces interactively
  (in-ns 'myapp.foo.bar)
  (clojure.core/refer-clojure)
  (require '[clojure.walk :as walk])
  (walk/keywordize-keys {"a" 1})
  (ns-aliases 'myapp.foo.bar)
  (in-ns 'user)

  ;; in-ns on a brand-new namespace requires refer-clojure
  (in-ns 'myapp.never-created)
  (clojure.core/refer-clojure)
  (defn say-hello [name] (println "Hello," name "!"))
  (say-hello "Jane")

  ;; Verbose require
  (require '[clojure.edn] :verbose))
