(ns e5.three-way
  (:require [statecharts.core :as fsm]))

(def all-red {:w :r :n :r :s :r})

(defn set-lights [lights]
  (fsm/assign (fn [ctx _] (merge ctx lights))))

;; While running, each direction receives green once per rotation.
;; While halting, only the current direction completes its cycle.
;; A :run event during halting resumes the same direction and colour.
(defn direction-states [direction ra green amber next-ra]
  (let [show (fn [colour]
               (set-lights (assoc all-red direction colour)))]
    {:running
     {ra    {:entry (show :ra)
             :on {:next green
                  :halt [:> :halting ra]}}
      green {:entry (show :g)
             :on {:next amber
                  :halt [:> :halting green]}}
      amber {:entry (show :a)
             :on {:next next-ra
                  :halt [:> :halting amber]}}}

     :halting
     {ra    {:entry (show :ra)
             :on {:next green
                  :run [:> :running ra]}}
      green {:entry (show :g)
             :on {:next amber
                  :run [:> :running green]}}
      amber {:entry (show :a)
             :on {:next [:> :halted]
                  :run [:> :running amber]}}}}))

(def three-way
  (let [phases (merge-with merge
                           (direction-states :w :w-ra :w-g :w-a :n-ra)
                           (direction-states :n :n-ra :n-g :n-a :s-ra)
                           (direction-states :s :s-ra :s-g :s-a :w-ra))]
    (fsm/machine
     {:id :three-way
      :initial :halted
      :context all-red

      :states
      {:halted
       {:entry (set-lights all-red)
        :on {:run [:> :running :all-red]}}

       :running
       {:initial :all-red
        :states (assoc (:running phases)
                       :all-red
                       {:entry (set-lights all-red)
                        :on {:next :w-ra
                             :halt [:> :halted]}})}

       :halting
       {:initial :w-ra
        :states (:halting phases)}}})))

;; Keep the name used by existing callers.
(def machine three-way)

(comment
  (def service (fsm/service three-way))
  (fsm/start service)

  ;; Evaluate this block to inspect the colours after each event.
  (doseq [event [:run :next :halt :next :next :next :next]]
    (fsm/send service event)
    (println event (select-keys (fsm/state service) [:w :n :s]))))