# Project 1 — Nightpass Survivor

A turn-based card game simulation. The Survivor holds a deck of cards, each with
an attack and health value; the Stranger attacks with an enemy card. Commands are
read line by line from an input file and results written to an output file.

| Command | Effect |
| --- | --- |
| `draw_card <id> <attack> <health>` | add a card to the deck |
| `battle <attack> <health> <healPool>` | play one card against the enemy, then revive from the discard pile |
| `steal_card <attack> <health>` | the Stranger removes the weakest card that strictly beats the given stats |
| `find_winning` | report the leader and their score |
| `deck_count` / `discard_pile_count` | report pile sizes |

The constraint that shapes the whole project: **no `java.util` data structures**.
Every container is hand-written, and inputs are large enough that the card
selection rules must run in logarithmic time rather than by scanning the deck.

## Card selection

Each `battle` picks the Survivor's card by the first rule that matches:

1. **Kill and survive** — smallest attack ≥ enemy health, and among those the
   smallest health > enemy attack. Card returns to the deck. (+2 / +1)
2. **Survive only** — largest attack among cards whose health > enemy attack.
   Card returns to the deck. (+1 / +1)
3. **Kill and die** — smallest attack ≥ enemy health. Card is discarded. (+2 / +2)
4. **Last resort** — the largest attack available. Card is discarded. (+1 / +2)

A returning card keeps its damage: health drops by the enemy attack and attack is
rescaled to `baseAttack × health / baseHealth`, floored at 1.

## How it is solved

- **`CardSet`** — AVL tree ordered by `(health, timeInserted)`. Provides
  `findFirstGE`, `findLastLE` and `getMaxHealth` in O(log n), which is what the
  "smallest health above a threshold" tie-breaks reduce to.
- **`CardAVL`** — AVL tree keyed by attack. Each node holds a `CardSet` of all
  cards sharing that attack, plus `maxHealthSubtree`, the maximum health anywhere
  in its subtree. That augmentation is the key to the four searches: a subtree
  whose max health cannot beat the enemy attack is skipped whole, so each
  priority rule is a single guided descent instead of a traversal.
- **`DiscardedCards`** — the discard pile, also a `CardSet`. The heal pool is
  spent greedily: repeatedly take the largest card with health ≤ remaining pool
  and fully heal it (base attack ×0.90); if none fits, partially heal the
  smallest card with health ≥ pool (base attack ×0.95) and stop.
- **`Card`** — plain data holder; `timeInserted` is the global line counter and
  breaks every tie.

## Build and run

```bash
javac -d out code/*.java
java -cp out Main input.txt output.txt
```

`misc/test_runner.py` is the course-provided grader. It expects the original
submission layout (`src/`, `testcase_inputs/`, `testcase_outputs/`), not this
folder's layout.
