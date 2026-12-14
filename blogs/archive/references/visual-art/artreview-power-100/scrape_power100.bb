#!/usr/bin/env bb

(require '[babashka.http-client :as http]
         '[babashka.process :as proc]
         '[cheshire.core :as json]
         '[clojure.edn :as edn]
         '[clojure.java.io :as io]
         '[clojure.pprint :as pprint]
         '[clojure.string :as str])

(def edn-path "power100_2026.edn")
(def table-path "2026-artreview-power-100-table.md")
(def gemini-model "gemini-2.5-flash")

(defn get-api-key []
  (let [res (proc/shell {:out :string :err :string} "pass" "GEMINI_API_KEY")]
    (when-not (zero? (:exit res))
      (throw (ex-info (str "Failed to read GEMINI_API_KEY from pass: " (:err res)) {})))
    (str/trim (:out res))))

(defn load-edn []
  (if (.exists (io/file edn-path))
    (->> (edn/read-string (slurp edn-path))
         (into {} (map (juxt :rank identity))))
    {}))

(defn save-edn! [records-map]
  (let [sorted (->> (vals records-map)
                    (sort-by :rank)
                    vec)]
    (spit edn-path (with-out-str (pprint/pprint sorted)))
    (println "Saved" (count sorted) "records to" edn-path)))

(defn parse-table [path]
  (->> (str/split-lines (slurp path))
       (keep (fn [line]
               (when-let [[_ rank name url cat nat]
                          (re-matches #"^\|\s*(\d+)\s*\|\s*\[([^\]]+)\]\(([^)]+)\)\s*\|\s*([^|]*?)\s*\|\s*([^|]*?)\s*\|$" line)]
                 {:rank (parse-long rank)
                  :name (str/trim name)
                  :artreview-url (str/trim url)
                  :category (str/trim cat)
                  :nationality (str/trim nat)})))))

(defn extract-json-block [text]
  (let [cleaned (-> (or text "")
                    (str/replace #"(?s)^```json\s*" "")
                    (str/replace #"(?s)^```\s*" "")
                    (str/replace #"(?s)\s*```$" "")
                    str/trim)]
    (try
      (json/parse-string cleaned true)
      (catch Exception _
        (when-let [m (re-find #"(?s)\{.*\}" cleaned)]
          (try (json/parse-string m true) (catch Exception _ nil)))))))

(defn query-gemini [api-key {:keys [name category nationality]}]
  (let [url (str "https://generativelanguage.googleapis.com/v1beta/models/"
                 gemini-model ":generateContent?key=" api-key)
        prompt (format
                "Find the official contact details for %s (Category: %s, Nationality: %s), featured in the 2026 ArtReview Power 100.
If they do not have a personal or studio website/contact, fall back to their primary representing gallery, foundation, or affiliated institution's official website and public contact details.
Return ONLY a valid JSON object with these exact keys:
{
  \"website\": \"official personal, studio, gallery, foundation, or affiliated institution website URL (or empty string if none)\",
  \"emails\": [\"list of public contact/studio/gallery/press email addresses\"],
  \"phones\": [\"list of public contact/studio/gallery phone numbers\"],
  \"socials\": [\"list of official social media profile URLs (Instagram, X/Twitter, Facebook, LinkedIn, etc.)\"]
}"
                name category nationality)
        body (json/generate-string
              {:contents [{:parts [{:text prompt}]}]
               :tools [{:google_search {}}]})]
    (try
      (let [resp (http/post url {:headers {"Content-Type" "application/json"}
                                 :body body
                                 :timeout 30000})]
        (when (= 200 (:status resp))
          (let [parsed (json/parse-string (:body resp) true)
                text (get-in parsed [:candidates 0 :content :parts 0 :text])]
            (extract-json-block text))))
      (catch Exception e
        (binding [*out* *err*]
          (println "Gemini error for" name ":" (.getMessage e)))
        nil))))

(defn scrape-entry [api-key {:keys [rank name category nationality artreview-url] :as entry}]
  (if-let [info (query-gemini api-key entry)]
    (let [website (or (:website info) "")
          emails (vec (remove str/blank? (:emails info)))
          phones (vec (remove str/blank? (:phones info)))
          socials (vec (remove str/blank? (:socials info)))
          record {:rank rank
                  :name name
                  :category category
                  :nationality nationality
                  :artreview-url artreview-url
                  :website website
                  :emails emails
                  :phones phones
                  :socials socials
                  :updated-at (str (java.time.Instant/now))}]
      (println (format "[%3d/100] %s | web: %s | emails: %s"
                       rank name
                       (if (str/blank? website) "-" website)
                       (if (empty? emails) "-" (str/join "; " emails))))
      record)
    (do
      (println (format "[%3d/100] %s | SKIPPED (API/parse failure)" rank name))
      nil)))

(defn -main [& args]
  (let [limit (when-let [idx (some #(when (= "--limit" (nth args %)) %) (range (count args)))]
                (parse-long (nth args (inc idx))))
        force? (boolean (some #(= "--force" %) args))
        existing (load-edn)
        entries (cond->> (parse-table table-path)
                  (not force?) (remove #(contains? existing (:rank %)))
                  limit (take limit))
        api-key (when (seq entries) (get-api-key))]
    (println "Starting Gemini-grounded lookup of" (count entries) "entries into" edn-path "...")
    (let [updated (reduce (fn [acc entry]
                            (if-let [rec (scrape-entry api-key entry)]
                              (let [next-acc (assoc acc (:rank rec) rec)]
                                (save-edn! next-acc)
                                (Thread/sleep (+ 1500 (rand-int 2501)))
                                next-acc)
                              (do
                                (Thread/sleep (+ 1500 (rand-int 2501)))
                                acc)))
                          existing
                          entries)]
      (save-edn! updated))
    (println "Done.")))

(apply -main *command-line-args*)
