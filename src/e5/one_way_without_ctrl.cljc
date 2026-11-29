(ns e5.one-way-without-ctrl
  (:require [statecharts.core :as fsm]))

;; Statechart specification for a one-way traffic light without run/halt control.
;; - Starts in the :r (red) state (R6)
;; - Only changes colour upon receiving the :next event (R5)
;; - Loops indefinitely following the standard UK display cycle: :r -> :ra -> :g -> :a -> :r (R3, R7)
(def machine
  (fsm/machine
   {:id      :one-way-without-ctrl
    :initial :r
    :states  {:r  {:on {:next :ra}}
              :ra {:on {:next :g}}
              :g  {:on {:next :a}}
              :a  {:on {:next :r}}}}))

(comment
  ;; Example of initializing and running the statechart in the REPL:
  (def service (fsm/service machine))
  (fsm/start service)

  ;; Check the current state (returns :r)
  (fsm/value service)

  ;; Send :next events to step through one full cycle
  (fsm/send service :next) ; => :ra
  (fsm/send service :next) ; => :g
  (fsm/send service :next) ; => :a
  (fsm/send service :next) ; => :r

  ;; Test sending other events (R5: light colour must not change)
  (fsm/send service :run)  ; => remains :r
  (fsm/send service :halt) ; => remains :r
  )