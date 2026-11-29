# One-Way Traffic Light (With Control)

```mermaid
stateDiagram-v2
    state ":halted" as halted {
        state ":r" as halted_r
        [*] --> halted_r
    }

    state ":running" as running {
        state ":r" as running_r
        state ":ra" as running_ra
        state ":g" as running_g
        state ":a" as running_a

        [*] --> running_r
        running_r --> running_ra : :next
        running_ra --> running_g : :next
        running_g --> running_a : :next
        running_a --> running_r : :next
    }

    state ":halting" as halting {
        state ":g" as halting_g
        state ":a" as halting_a

        halting_g --> halting_a : :next
    }

    [*] --> halted
    halted --> running : :run
    running_r --> halted : :halt
    running_ra --> halted : :halt
    running_g --> halting_g : :halt
    running_a --> halting_a : :halt
    halting_a --> halted : :next
```

The traffic light controller initializes in the **halted all-red state** (`[:halted :r]`), ignoring `:next` events until a `:run` command transitions the machine into `[:running :r]` to begin the standard UK display cycle (`:r` → `:ra` → `:g` → `:a` → `:r`). Once running, how the system responds to a `:halt` command depends on its current phase: if the signal is at `:r` or `:ra`, it **halts immediately to `[:halted :r]`**, whereas receiving `:halt` during `:g` or `:a` moves the machine into an **intermediate `:halting` state** (`[:halting :g]` or `[:halting :a]`), ensuring it completes the amber phase (`:a`) on subsequent `:next` events before safely resting at `[:halted :r]`.
