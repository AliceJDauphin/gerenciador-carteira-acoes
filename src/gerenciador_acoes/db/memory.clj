(ns gerenciador-acoes.db.memory
  (:require [clojure.java.io :as io])
  (:import (java.util UUID)))

;; Estado global da aplicação usando átomos
(defonce transacoes (atom []))
(defonce carteira (atom {}))

(defn gerar-id []
  (str (UUID/randomUUID)))

(defn criar-transacao [tipo data ticker quantidade preco-unitario]
  (let [valor-total (* quantidade preco-unitario)]
    {:id (gerar-id)
     :tipo tipo
     :data data
     :ticker ticker
     :quantidade quantidade
     :preco-unitario preco-unitario
     :valor-total valor-total}))

(defn adicionar-transacao! [transacao]
  (swap! transacoes conj transacao)
  transacao)

(defn obter-transacoes []
  @transacoes)

(defn obter-transacoes-por-periodo [data-inicio data-fim]
  (filter (fn [transacao]
            (and (>= (:data transacao) data-inicio)
                 (<= (:data transacao) data-fim)))
          @transacoes))

(defn atualizar-saldo-carteira! [ticker quantidade]
  (swap! carteira update ticker 
         (fn [saldo-atual]
           (let [novo-saldo (+ (or saldo-atual 0) quantidade)]
             (if (< novo-saldo 0)
               (throw (Exception. (str "Saldo insuficiente para " ticker)))
               novo-saldo)))))

(defn obter-saldo-carteira []
  @carteira)

(defn calcular-saldo-total []
  (reduce + (vals @carteira)))

(defn limpar-dados! []
  (reset! transacoes [])
  (reset! carteira {}))
