(ns build
  (:require [clojure.java.io :as io])
  (:import [java.nio.file AtomicMoveNotSupportedException CopyOption Files StandardCopyOption]
           [java.nio.file.attribute FileAttribute]
           [javax.tools ToolProvider]))

(set! *warn-on-reflection* true)

(defn- delete-tree! [^java.io.File root]
  (when (.exists root)
    (doseq [file (reverse (file-seq root))]
      (Files/deleteIfExists (.toPath ^java.io.File file)))))

(defn- publish-classes! [source target]
  (try
    (Files/move source target
                (into-array CopyOption [StandardCopyOption/ATOMIC_MOVE]))
    (catch AtomicMoveNotSupportedException _
      (Files/move source target (make-array CopyOption 0)))))

(defn javac [_]
  (let [compiler (ToolProvider/getSystemJavaCompiler)
        target-dir (io/file "target")
        output-dir (io/file "target/classes")
        sources (->> (file-seq (io/file "src/java"))
                     (filter #(and (.isFile ^java.io.File %)
                                   (.endsWith (.getName ^java.io.File %) ".java")))
                     (sort-by #(.getPath ^java.io.File %))
                     vec)]
    (when-not compiler
      (throw (ex-info "A JDK is required to prepare http-kit" {})))
    (when (empty? sources)
      (throw (ex-info "No http-kit Java sources found" {})))
    (when (.exists output-dir)
      (throw (ex-info "Refusing to replace existing target/classes" {})))
    (.mkdirs target-dir)
    (let [temp-path (Files/createTempDirectory
                     (.toPath target-dir) "classes."
                     (make-array FileAttribute 0))
          temp-dir (.toFile temp-path)]
      (try
        (with-open [file-manager (.getStandardFileManager compiler nil nil nil)]
          (let [units (.getJavaFileObjectsFromFiles file-manager sources)
                options ["--release" "8" "-g" "-d" (.getPath temp-dir)]
                task (.getTask compiler nil file-manager nil options nil units)]
            (when-not (.call task)
              (throw (ex-info "Failed to compile http-kit Java sources" {})))))
        (publish-classes! temp-path (.toPath output-dir))
        (finally
          (delete-tree! temp-dir))))))
