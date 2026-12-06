(ns compress
  (:require [clojure.string :as string]))

;; ---------- loading frequency ----------

(defn load-frequencies
  "Reads frequency.txt (whitespace-separated) -> map of word -> rank among
  distinct words, so repeated words from phrases are ignored."
  []
  (let [f (java.io.File. "frequency.txt")]
    (if (.exists f)
      (->> (string/split (string/trim (string/replace (slurp f) #"^\uFEFF" ""))
                         #"\s+")
           distinct
           (map-indexed (fn [i w] [w i]))
           (into {}))
      (do (println "Error: frequency.txt not found!") {}))))

(def freq-map (load-frequencies))
(def index->word (zipmap (vals freq-map) (keys freq-map)))

;; ---------- compression ----------

(defn tokenize [text]
  ;; words (with apostrophes), integers, or any single other symbol
  (re-seq #"[A-Za-z]+(?:'[A-Za-z]+)*|\d+|[^\sA-Za-z\d]" text))

(defn lookup [token]
  (when (re-matches #"[A-Za-z].*" token)
    (or (get freq-map (string/lower-case token))
        (get freq-map token))))

(defn encode-token [token]
  (if (re-matches #"\d+" token)
    (str "@" token "@")
    (if-let [i (lookup token)]
      (str i)
      token)))

(defn compress-text [text]
  (string/join " " (map encode-token (tokenize text))))

;; ---------- decompression ----------

(defn decode-token [token]
  (cond
    (re-matches #"\d+" token)   (get index->word (parse-long token) token)
    (re-matches #"@\d+@" token) (subs token 1 (dec (count token)))
    :else token))

(def no-space-before #{"," "." "?" "!" ")" "]"})
(def no-space-after  #{"(" "[" "@" "$"})

(defn join-tokens [tokens]
  (apply str
         (map (fn [prev t]
                (if (or (nil? prev)
                        (no-space-before t)
                        (no-space-after prev))
                  t
                  (str " " t)))
              (cons nil tokens)
              tokens)))

(defn capitalize-sentences [text]
  (string/replace text #"(^|[.?!]\s)([a-z])"
                  (fn [[_ pre ch]] (str pre (string/upper-case ch)))))

(defn decompress-text [compressed]
  (->> (string/split (string/trim compressed) #"\s+")
       (map decode-token)
       join-tokens
       capitalize-sentences))