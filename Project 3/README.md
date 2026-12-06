# Project 3 — Resistance Network

An undirected graph that changes as commands arrive. Hosts carry a *clearance*
level; backdoors between them carry *latency*, *bandwidth* and a *firewall*
level, and can be sealed and unsealed. Commands are read from an input file and
results written to an output file.

| Command | Effect |
| --- | --- |
| `spawn_host <id> <clearance>` | add a host (ids are uppercase, digits and `_`) |
| `link_backdoor <h1> <h2> <latency> <bandwidth> <firewall>` | add an edge |
| `seal_backdoor <h1> <h2>` | toggle an edge between sealed and unsealed |
| `trace_route <src> <dst> <minBandwidth> <lambda>` | cheapest usable route |
| `simulate_breach <host>` | is it an articulation point? |
| `simulate_breach <h1> <h2>` | is that backdoor a bridge? |
| `scan_connectivity` | component count |
| `oracle_report` | hosts, unsealed backdoors, connectivity, cycles, averages |

Again **no `java.util` data structures**, so the hash map, queue and heap are
hand-written.

## Routing

An edge is usable only if it is unsealed, its bandwidth is at least
`minBandwidth`, and the clearance of the host you are *leaving* is at least the
edge's firewall level. The last rule means a low-clearance host can be a
dead end — reachable, but impossible to route onward through.

`lambda` changes the problem, not just the weights:

- **λ = 0** — plain shortest latency, solved with Dijkstra. It runs **backwards
  from the target**, which makes the lexicographically smallest path fall out of
  parent assignment instead of needing a separate tie-break pass.
- **λ > 0** — the *n*-th hop of a route costs `latency + λ(n−1)`, so an edge's
  cost depends on how far along the path it sits and Dijkstra's optimal-substructure
  assumption no longer holds. This is handled as a search over
  `State(cost, steps, vertex, parent)` in a min-heap, keeping a Pareto frontier of
  `(cost, steps)` pairs per vertex: a new state is discarded only if an existing
  pair dominates it on both. Fewer hops can justify a higher raw latency, so the
  winning route genuinely differs from the λ = 0 answer.

## How it is solved

- **`Dictionary<V>`** — hash map with separate chaining and resize; holds the
  host registry and each host's neighbour-keyed edge table, giving O(1) "does
  this backdoor exist" checks for `link_backdoor` and `seal_backdoor`.
- **`Vertex`** — adjacency list for traversal plus that edge `Dictionary` for
  lookup.
- **`MinHeap<T extends Comparable<T>>`** — generic binary heap, used for both
  routing modes.
- **`State`** — a path node that compares on cost, then hop count, then the path
  lexicographically, so the heap itself resolves ties.
- **Connectivity, articulation points and bridges** — one BFS component counter
  that optionally skips a banned vertex or a banned edge. Removing a host or edge
  is "significant" exactly when the component count rises, which answers
  `simulate_breach` in both forms. The same BFS reports whether any component
  contains a cycle, which `oracle_report` needs.

## Build and run

```bash
javac -d out code/*.java
java -cp out Main misc/sample_input.txt output.txt
```

`misc/sample_input.txt` is a 52-command scenario on an 11-host, 3-component
network. The same pair of hosts is routed with different bandwidth floors and
λ values so each parameter visibly changes the chosen path, and it covers a
firewall dead end, seal/unseal, an articulation point, a bridge, and the
validation errors.
