# One-Way Traffic Light (Without Control)

```mermaid
stateDiagram-v2
    state ":r" as r
    state ":ra" as ra
    state ":g" as g
    state ":a" as a

    [*] --> r
    r --> ra : :next
    ra --> g : :next
    g --> a : :next
    a --> r : :next
```

 The system **starts running from the red state (`:r`)** as required by the specification and proceeds to **follow the UK cycle** by transitioning through **red-amber (`:ra`)**, then **green (`:g`)**, and finally **amber (`:a`)** at the end of the cycle. However, it **does not stop at amber**; instead, it **transitions back to red (`:r`) to begin a new cycle** following the same sequence. Additionally, in this `one-way-without-ctrl` configuration, **the light only transitions when receiving the `:next` event** as required, while **`:run` and `:halt` are ignored** since they are not included in the workflow.