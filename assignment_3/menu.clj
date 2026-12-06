(ns menu
  (:require [compress :as comp]))

(defn file-exists? [fname]
  (.exists (java.io.File. fname)))

(defn prompt-file []
  (print "\nPlease enter a file name => ")
  (flush)
  (.trim (or (read-line) "")))

(defn show-menu []
  (println "\n\n*** Compression Menu ***")
  (println "------------------\n")
  (println "1. Display list of files")
  (println "2. Display file contents")
  (println "3. Compress a file")
  (println "4. Uncompress a file")
  (println "5. Exit")
  (print "\nEnter an option? ")
  (flush)
  (.trim (or (read-line) "5")))

(defn option1 []
  (println "\nFile List:")
  (doseq [f (file-seq (java.io.File. "."))
          :when (and (.isFile f) (= "." (.getParent f)))]
    (println "*" (.getPath f))))

(defn option2 []
  (let [fname (prompt-file)]
    (if (file-exists? fname)
      (println "\n" (slurp fname))
      (println "Oops: specified file does not exist"))))

(defn option3 []
  (let [fname (prompt-file)]
    (if (file-exists? fname)
      (do (spit (str fname ".ct") (comp/compress-text (slurp fname)))
          (println "Compressed to" (str fname ".ct")))
      (println "Oops: specified file does not exist"))))

(defn option4 []
  (let [fname (prompt-file)]
    (if (file-exists? fname)
      (println "\n" (comp/decompress-text (slurp fname)))
      (println "Oops: specified file does not exist"))))

(defn -main []
  (loop []
    (let [choice (show-menu)]
      (case choice
        "1" (do (option1) (recur))
        "2" (do (option2) (recur))
        "3" (do (option3) (recur))
        "4" (do (option4) (recur))
        "5" (println "Goodbye")
        (do (println "Invalid option") (recur))))))

(-main)