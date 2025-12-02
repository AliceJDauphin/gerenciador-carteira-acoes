(ns gerenciador-acoes.core-test
  (:require [clojure.test :refer :all]
            [gerenciador-acoes.core :refer :all]
            [gerenciador-acoes.db.memory :as db]
            [gerenciador-acoes.domain.transacoes :as transacoes]))

(deftest test-criar-transacao
  (testing "Criação de transação"
    (let [transacao (db/criar-transacao :compra "2024-01-01" "PETR4" 100 25.0)]
      (is (= (:tipo transacao) :compra))
      (is (= (:ticker transacao) "PETR4"))
      (is (= (:quantidade transacao) 100))
      (is (= (:preco-unitario transacao) 25.0))
      (is (= (:valor-total transacao) 2500.0)))))

(deftest test-adicionar-transacao
  (testing "Adição de transação ao banco"
    (db/limpar-dados!)
    (let [transacao (db/criar-transacao :compra "2024-01-01" "PETR4" 100 25.0)]
      (db/adicionar-transacao! transacao)
      (is (= (count (db/obter-transacoes)) 1)))))

(deftest test-saldo-carteira
  (testing "Atualização de saldo da carteira"
    (db/limpar-dados!)
    (db/atualizar-saldo-carteira! "PETR4" 100)
    (let [saldo (db/obter-saldo-carteira)]
      (is (= (get saldo "PETR4") 100)))))

(deftest test-registrar-compra
  (testing "Registro de compra com mock"
    (db/limpar-dados!)
    (let [resultado (transacoes/registrar-compra "2024-01-01" "PETR4" 100)]
      (is (:sucesso resultado))
      (is (contains? resultado :transacao)))))

(deftest test-health-check
  (testing "Teste básico de saúde"
    (is (= 1 1))))
