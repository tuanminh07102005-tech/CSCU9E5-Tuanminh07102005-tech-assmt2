(ns e5.one-way-without-ctrl-test
  (:require [clojure.test :refer [deftest is testing]]
            [statecharts.core :as fsm]
            [e5.one-way-without-ctrl :as sut]))

(deftest one-way-without-ctrl-test
  (let [service (fsm/service sut/machine)]
    (fsm/start service)

    (testing "R6: Khởi đầu ở trạng thái đỏ :r"
      (is (= :r (fsm/value service))))

    (testing "R3 & R7: Lặp đúng chu kỳ UK :r -> :ra -> :g -> :a -> :r"
      (is (= :ra (fsm/send service :next)))
      (is (= :g  (fsm/send service :next)))
      (is (= :a  (fsm/send service :next)))
      (is (= :r  (fsm/send service :next))))

    (testing "R5: Chỉ đổi màu khi nhận :next, bỏ qua sự kiện khác"
      (is (= :r (fsm/send service :run)))
      (is (= :r (fsm/send service :halt))))))