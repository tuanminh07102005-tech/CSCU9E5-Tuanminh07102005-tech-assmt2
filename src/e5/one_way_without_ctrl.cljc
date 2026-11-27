(ns e5.one-way-without-ctrl
  (:require [statecharts.core :as fsm]))

;; Đặc tả statechart cho đèn giao thông 1 chiều không có điều khiển chạy/dừng.
;; - Khởi đầu ở trạng thái :r (R6)
;; - Chỉ đổi màu khi nhận sự kiện :next (R5)
;; - Lặp vô hạn theo chu kỳ chuẩn UK: :r -> :ra -> :g -> :a -> :r (R3, R7)
(def machine
  (fsm/machine
   {:id      :one-way-without-ctrl
    :initial :r
    :states  {:r  {:on {:next :ra}}
              :ra {:on {:next :g}}
              :g  {:on {:next :a}}
              :a  {:on {:next :r}}}}))

(comment
  ;; Ví dụ cách khởi tạo và chạy thử trên REPL:
  (def service (fsm/service machine))
  (fsm/start service)

  ;; Kiểm tra trạng thái hiện tại (trả về :r)
  (fsm/value service)

  ;; Gửi sự kiện :next để chạy qua 1 chu kỳ đầy đủ
  (fsm/send service :next) ; => :ra
  (fsm/send service :next) ; => :g
  (fsm/send service :next) ; => :a
  (fsm/send service :next) ; => :r

  ;; Thử gửi sự kiện khác (R5: đèn không đổi màu)
  (fsm/send service :run)  ; => vẫn là :r
  (fsm/send service :halt) ; => vẫn là :r
  )