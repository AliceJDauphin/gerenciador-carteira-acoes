(ns gerenciador-acoes.core
  (:require [org.httpkit.server :as server]
            [gerenciador-acoes.api.routes :as routes]
            [clojure.tools.logging :as log])
  (:gen-class))

(defonce server (atom nil))

(defn stop-server []
  (when-not (nil? @server)
    (@server :timeout 100)
    (reset! server nil)
    (log/info "Servidor parado")))

(defn start-server [port]
  (reset! server (server/run-server routes/app {:port port}))
  (log/info (str "Servidor iniciado na porta " port)))

(defn -main
  "Ponto de entrada da aplicação"
  [& args]
  (let [port (Integer/parseInt (or (System/getenv "PORT") "3000"))]
    (start-server port)
    (log/info "Aplicação Gerenciador de Ações iniciada!")))
