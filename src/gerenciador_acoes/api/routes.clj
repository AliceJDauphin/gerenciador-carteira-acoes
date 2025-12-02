(ns gerenciador-acoes.api.routes
  (:require [compojure.core :refer :all]
            [compojure.route :as route]
            [ring.middleware.json :refer [wrap-json-body wrap-json-response]]
            [ring.middleware.params :refer [wrap-params]]
            [ring.middleware.keyword-params :refer [wrap-keyword-params]]
            [gerenciador-acoes.api.handler :as handler]))

(defroutes api-routes
  ;; Ações
  (GET "/api/acoes/:ticker" [ticker] 
    (handler/obter-dados-acao ticker))
  
  ;; Transações
  (POST "/api/transacoes/compra" req 
    (handler/registrar-compra req))
  
  (POST "/api/transacoes/venda" req 
    (handler/registrar-venda req))
  
  (GET "/api/transacoes" req
    (handler/obter-transacoes req))
  
  ;; Extrato e Saldo
  (GET "/api/extrato" req
    (handler/obter-extrato req))
  
  (GET "/api/carteira/saldo" req
    (handler/obter-saldo-carteira req))
  
  ;; Health check
  (GET "/api/health" []
    {:status 200
     :body {:status "online"
            :timestamp (System/currentTimeMillis)}})
  
  ;; Rota raiz
  (GET "/" []
    {:status 200
     :body {:message "API Gerenciador de Ações"
            :version "1.0.0"
            :endpoints ["/api/acoes/:ticker"
                        "/api/transacoes/compra"
                        "/api/transacoes/venda"
                        "/api/extrato"
                        "/api/carteira/saldo"]}}))

(def app
  (-> api-routes
      wrap-keyword-params
      wrap-params
      (wrap-json-body {:keywords? true})
      wrap-json-response))
