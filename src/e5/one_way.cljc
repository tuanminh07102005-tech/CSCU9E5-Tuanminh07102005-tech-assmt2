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
                                            :halt :halted}}   ; đang :r -> dừng ngay về :r
                                  :ra {:on {:next :g
                                            :halt :halted}}   ; đang :ra -> dừng ngay về :r
                                  :g  {:on {:next :a
                                            :halt :halting.g}} ; đang :g -> ghi nhớ dừng, đi tiếp :a
                                  :a  {:on {:next :r
                                            :halt :halting.a}}}} ; đang :a -> ghi nhớ dừng, chờ hết :a
              :halting {:on     {:run :running}
                        :states {:g {:on {:next :a}}
                                 :a {:on {:next :halted}}}}}})) ; hết pha :a -> về :halted (:r)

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