(ns gerenciador-acoes.api.handler
  (:require [gerenciador-acoes.domain.transacoes :as transacoes]
            [gerenciador-acoes.external.api-financeira :as api]
            [gerenciador-acoes.db.memory :as db]
            [ring.util.response :as response]
            [cheshire.core :as json]))

(defn obter-dados-acao [ticker]
  (let [resultado (api/buscar-dados-acao ticker)]
    (if (:sucesso resultado)
      (response/response resultado)
      (response/not-found {:erro (:erro resultado)}))))

(defn registrar-compra [request]
  (let [{:keys [data ticker quantidade]} (:body request)]
    (try
      (let [resultado (transacoes/registrar-compra data ticker quantidade)]
        (if (:sucesso resultado)
          (response/created 
            "/api/transacoes"
            (:transacao resultado))
          (response/bad-request {:erro (:erro resultado)})))
      (catch Exception e
        (response/bad-request {:erro (.getMessage e)})))))

(defn registrar-venda [request]
  (let [{:keys [data ticker quantidade]} (:body request)]
    (try
      (let [resultado (transacoes/registrar-venda data ticker quantidade)]
        (if (:sucesso resultado)
          (response/created 
            "/api/transacoes"
            (:transacao resultado))
          (response/bad-request {:erro (:erro resultado)})))
      (catch Exception e
        (response/bad-request {:erro (.getMessage e)})))))

(defn obter-extrato [request]
  (let [params (:params request)
        inicio (or (:inicio params) "2024-01-01")
        fim (or (:fim params) "2024-12-31")]
    (response/response
      {:extrato (transacoes/obter-extrato inicio fim)
       :periodo {:inicio inicio :fim fim}
       :total (count (transacoes/obter-extrato inicio fim))})))

(defn obter-saldo-carteira [request]
  (response/response
    {:saldo-por-acao (db/obter-saldo-carteira)
     :saldo-total (db/calcular-saldo-total)
     :total-investido (transacoes/calcular-total-investido)
     :lucro-prejuizo (transacoes/calcular-lucro-prejuizo)}))

(defn obter-transacoes [request]
  (response/response
    {:transacoes (db/obter-transacoes)
     :total (count (db/obter-transacoes))}))
