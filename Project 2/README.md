# Project 2 — GigMatch Pro

A freelancer marketplace simulation. Customers request services, freelancers are
ranked and matched automatically, jobs complete or get cancelled, and the
platform settles up at month boundaries. Commands are read from an input file and
results written to an output file.

| Command | Effect |
| --- | --- |
| `register_customer <id>` | add a customer |
| `register_freelancer <id> <service> <price> <T> <C> <R> <E> <A>` | add a freelancer with five skill scores |
| `request_job <customer> <service> <topK>` | list the top K by composite score, auto-employ the best |
| `employ_freelancer <customer> <freelancer>` | employ a specific freelancer |
| `complete_and_rate <freelancer> <rating>` | finish a job, bill the customer, apply the rating |
| `cancel_by_freelancer` / `cancel_by_customer` | cancel, with asymmetric penalties |
| `blacklist` / `unblacklist <customer> <freelancer>` | exclude a freelancer from a customer's matches |
| `change_service <freelancer> <service> <price>` | queue a change for the month boundary |
| `update_skill <freelancer> <T> <C> <R> <E> <A>` | overwrite skill scores |
| `simulate_month` | apply queued changes, burnout and loyalty tiers |
| `query_freelancer` / `query_customer <id>` | report state |

As in Project 1, **no `java.util` data structures** are permitted, so the hash map
and the heap are both hand-written.

## Ranking

A freelancer's composite score is

```
floor(10000 × (0.55 × skillMatch + 0.25 × rating/5 + 0.20 × reliability − 0.45 × burnout))
```

where `skillMatch` is the dot product of the five skill scores with per-service
weights (normalised), and `reliability` is `completions / (completions + cancellations)`.
Ties break on the lexicographically smaller id.

Three rules make the simulation stateful rather than a pure lookup:

- **Burnout** — 5 or more completed jobs within a month sets it at the next
  `simulate_month`, costing a flat 0.45 and usually dropping the best freelancer
  below the rest. Two or fewer clears it.
- **Loyalty tiers** — accumulated spend promotes a customer through
  BRONZE → SILVER → GOLD → PLATINUM, worth a 0/5/10/15% subsidy on later jobs.
- **Platform ban** — 5 cancellations within one month removes a freelancer
  entirely.

## How it is solved

- **`Dictionary<V>`** — hash map with 64-bit hashing, power-of-two capacity,
  separate chaining and a 0.75 load factor with resize. Used for the customer and
  freelancer registries and for each customer's blacklist.
- **`Heap`** — max-heap on composite score, one per service (10 total), so
  `request_job` pops K candidates instead of sorting everyone. A `positionMap`
  tracks each freelancer's index, which turns the otherwise-impossible arbitrary
  delete into O(log n) — needed because employing, rating or re-skilling a
  freelancer changes their score and forces a reinsert.
- **`FreeLancer` / `Customer`** — own their state transitions, so scores and
  tiers stay consistent with the heap.
- **Deferred updates** — `change_service` only records the request.
  `simulate_month` then re-heaps *only* the freelancers whose composite actually
  moves (`doesChange()`); everyone else takes a cheap in-place update. This keeps
  the month boundary from costing a full rebuild.

## Build and run

```bash
javac -d out code/*.java
java -cp out Main misc/sample_input.txt output.txt
```

`misc/sample_input.txt` is a 66-command scenario that exercises each command,
both cancellation paths, burnout, a tier promotion and its subsidy, the platform
ban, and the validation errors.
