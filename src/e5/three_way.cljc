(ns e5.three-way
  (:require [statecharts.core :as fsm]))

(def all-red {:w :r :n :r :s :r})

(defn set-lights [lights-map]
  (fsm/assign (fn [ctx _] (merge ctx lights-map))))

;; Design Decisions:
;; - Context {:w :r, :n :r, :s :r}: Tracks individual signal colours directly using
;;   the required keywords while ensuring R6 (all-red at initialization).
;; - Overlapping :a -> :r with next :r -> :ra (R2): Minimizes cycle length to 9
;;   :next events per full rotation (:w -> :n -> :s -> :w) without violating R4,
;;   since :ra is a stop-preparation phase rather than :g or :a.
;; - Graceful halt (:halting sub-states, R10): If :halt arrives during :ra, lights
;;   return immediately to all-red. If :halt arrives during :g or :a, the active
;;   direction finishes its mandatory :a warning phase before locking in :halted.
(def machine
  (fsm/machine
   {:id      :three-way
    :initial :halted
    :context all-red

    :states
    {:halted
     {:entry (set-lights all-red)
      :on    {:run [:> :running :all-red]}}

     :running
     {:initial :all-red
      :states
      {:all-red {:on {:next :w-ra
                      :halt [:> :halted]}}

       ;; Hướng Tây (:w)
       :w-ra {:entry (set-lights {:w :ra :n :r :s :r})
              :on    {:next :w-g
                      :halt [:> :halted]}}
       :w-g  {:entry (set-lights {:w :g :n :r :s :r})
              :on    {:next :w-a
                      :halt [:> :halting :w-g]}}
       :w-a  {:entry (set-lights {:w :a :n :r :s :r})
              :on    {:next :n-ra
                      :halt [:> :halting :w-a]}}

       ;; Hướng Bắc (:n)
       :n-ra {:entry (set-lights {:w :r :n :ra :s :r})
              :on    {:next :n-g
                      :halt [:> :halted]}}
       :n-g  {:entry (set-lights {:w :r :n :g :s :r})
              :on    {:next :n-a
                      :halt [:> :halting :n-g]}}
       :n-a  {:entry (set-lights {:w :r :n :a :s :r})
              :on    {:next :s-ra
                      :halt [:> :halting :n-a]}}

       ;; Hướng Nam (:s)
       :s-ra {:entry (set-lights {:w :r :n :r :s :ra})
              :on    {:next :s-g
                      :halt [:> :halted]}}
       :s-g  {:entry (set-lights {:w :r :n :r :s :g})
              :on    {:next :s-a
                      :halt [:> :halting :s-g]}}
       :s-a  {:entry (set-lights {:w :r :n :r :s :a})
              :on    {:next :w-ra
                      :halt [:> :halting :s-a]}}}}

     :halting
     {:initial :w-g
      :states
      {:w-g {:on {:next :w-a
                  :run  [:> :running :w-g]}}
       :w-a {:entry (set-lights {:w :a :n :r :s :r})
             :on    {:next [:> :halted]
                     :run  [:> :running :w-a]}}

       :n-g {:on {:next :n-a
                  :run  [:> :running :n-g]}}
       :n-a {:entry (set-lights {:w :r :n :a :s :r})
             :on    {:next [:> :halted]
                     :run  [:> :running :n-a]}}

       :s-g {:on {:next :s-a
                  :run  [:> :running :s-g]}}
       :s-a {:entry (set-lights {:w :r :n :r :s :a})
             :on    {:next [:> :halted]
                     :run  [:> :running :s-a]}}}}}}))

(comment
  (def service (fsm/service machine))
  (fsm/start service)
  (fsm/send service :run)

  ;; Chạy 2 vòng lặp đầy đủ (18 bước :next)
  (dotimes [i 18]
    (fsm/send service :next)
    (println (str "Bước " (inc i) ":")
             (select-keys (fsm/state service) [:w :n :s])))

  ;; Kiểm tra :halt giữa chừng lúc :w đang :g
  (fsm/send service :next)
  (fsm/send service :next)
  (fsm/send service :halt)
  (fsm/state service)
  (fsm/send service :next)
  (fsm/send service :next)
  (fsm/state service))