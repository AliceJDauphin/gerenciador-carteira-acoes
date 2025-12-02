(defproject gerenciador-acoes "0.1.0-SNAPSHOT"
  :description "Gerenciador de Carteira de Ações - T300"
  :url "https://github.com/seu-usuario/gerenciador-acoes"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.11.1"]
                 [http-kit "2.6.0"]
                 [compojure "1.7.0"]
                 [ring/ring-json "0.5.1"]
                 [cheshire "5.11.0"]
                 [clj-http "3.12.3"]
                 [clj-time "0.15.2"]]
  :main ^:skip-aot gerenciador-acoes.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
