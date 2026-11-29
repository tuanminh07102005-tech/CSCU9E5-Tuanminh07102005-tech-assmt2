(ns e5.one-way
  (:require [statecharts.core :as fsm]))

(def machine
  (fsm/machine
   {:id      :one-way
    :initial :halted
    :states  {:halted  {:initial :r
                        :on      {:run :running}
                        :states  {:r {}}}
              :running {:initial :r
                        :states  {:r  {:on {:next :ra
                                            :halt :halted}}    ; at :r -> halt immediately to :r
                                  :ra {:on {:next :g
                                            :halt :halted}}    ; at :ra -> halt immediately to :r
                                  :g  {:on {:next :a
                                            :halt :halting.g}} ; at :g -> record halt request, proceed to :a
                                  :a  {:on {:next :r
                                            :halt :halting.a}}}} ; at :a -> record halt request, wait for :a to finish
              :halting {:states {:g {:on {:next :a}}
                                 :a {:on {:next :halted}}}}}})) ; finish :a phase -> return to :halted (:r)

(comment
  (def service (fsm/service machine))
  (fsm/start service)
  (fsm/value service)        ; => [:halted :r]
  (fsm/send service :next)   ; => [:halted :r]
  (fsm/send service :run)    ; => [:running :r]
  (fsm/send service :next)   ; => [:running :ra]
  (fsm/send service :next)   ; => [:running :g]
  (fsm/send service :halt)   ; => [:halting :g]
  (fsm/send service :next)   ; => [:halting :a]
  (fsm/send service :next))  ; => [:halted :r]