(ns gerenciador-acoes.external.api-financeira
  (:require [clj-http.client :as http]
            [cheshire.core :as json]))

(def ^:private api-keys ["sua-chave-brapi-aqui" "outra-chave-backup"])

(defn- rotacionar-api-key []
  (let [index (rand-int (count api-keys))]
    (nth api-keys index)))

(defn buscar-dados-acao [ticker]
  (try
    (let [api-key (rotacionar-api-key)
          url "https://brapi.dev/api/quote/"
          params {:token api-key
                  :modules "summaryDetail"}
          response (http/get (str url ticker) 
                             {:query-params params
                              :as :json})]
      
      (if (= 200 (:status response))
        (let [resultado (-> response :body :results first)]
          {:sucesso true
           :ticker (:symbol resultado)
           :nome (:longName resultado)
           :preco-atual (:regularMarketPrice resultado)
           :preco-abertura (:regularMarketOpen resultado)
           :preco-fechamento (:regularMarketPreviousClose resultado)
           :maxima (:regularMarketDayHigh resultado)
           :minima (:regularMarketDayLow resultado)
           :volume (:regularMarketVolume resultado)
           :hora-atualizacao (:regularMarketTime resultado)})
        {:sucesso false
         :erro "Ação não encontrada"}))
    
    (catch Exception e
      {:sucesso false
       :erro (.getMessage e)})))

;; Função mock para desenvolvimento (quando não há internet)
(defn buscar-dados-acao-mock [ticker]
  {:sucesso true
   :ticker ticker
   :nome (str "Empresa " ticker " S.A.")
   :preco-atual (+ 10.0 (rand 100.0))
   :preco-abertura 50.0
   :preco-fechamento 52.0
   :maxima 55.0
   :minima 48.0
   :volume 1000000
   :hora-atualizacao (System/currentTimeMillis)})
