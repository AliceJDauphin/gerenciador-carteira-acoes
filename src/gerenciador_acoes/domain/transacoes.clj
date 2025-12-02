(ns gerenciador-acoes.domain.transacoes
  (:require [gerenciador-acoes.db.memory :as db]
            [gerenciador-acoes.external.api-financeira :as api]
            [clj-time.core :as time]
            [clj-time.format :as f]))

(defn formatar-data [data-str]
  (try
    (let [formatter (f/formatter "yyyy-MM-dd")
          data (f/parse formatter data-str)]
      data)
    (catch Exception e
      (time/now))))

(defn registrar-compra [data ticker quantidade]
  (let [dados-acao (api/buscar-dados-acao ticker)]
    (if (:sucesso dados-acao)
      (let [transacao (db/criar-transacao 
                       :compra 
                       (formatar-data data) 
                       ticker 
                       quantidade 
                       (:preco-atual dados-acao))]
        (db/adicionar-transacao! transacao)
        (db/atualizar-saldo-carteira! ticker quantidade)
        {:sucesso true
         :transacao transacao})
      {:sucesso false
       :erro (:erro dados-acao)})))

(defn registrar-venda [data ticker quantidade]
  (let [dados-acao (api/buscar-dados-acao ticker)]
    (if (:sucesso dados-acao)
      (try
        (let [transacao (db/criar-transacao 
                         :venda 
                         (formatar-data data) 
                         ticker 
                         quantidade 
                         (:preco-atual dados-acao))]
          (db/adicionar-transacao! transacao)
          (db/atualizar-saldo-carteira! ticker (- quantidade))
          {:sucesso true
           :transacao transacao})
        (catch Exception e
          {:sucesso false
           :erro (.getMessage e)}))
      {:sucesso false
       :erro (:erro dados-acao)})))

(defn obter-extrato [data-inicio data-fim]
  (let [inicio (formatar-data data-inicio)
        fim (formatar-data data-fim)]
    (db/obter-transacoes-por-periodo inicio fim)))

(defn calcular-total-investido []
  (let [transacoes (db/obter-transacoes)]
    (reduce + (map :valor-total transacoes))))

(defn calcular-lucro-prejuizo []
  (let [transacoes (db/obter-transacoes)]
    (reduce (fn [total transacao]
              (if (= (:tipo transacao) :compra)
                (- total (:valor-total transacao))
                (+ total (:valor-total transacao))))
            0
            transacoes)))
