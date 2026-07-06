# Billing & Discounts — Design Notes (interview study sheet)

A working, in-memory solution for CodeZym #73. Compiles with plain `javac` (no Lombok),
verified against all 3 worked examples + edge cases via `Main`.

```
# from the project root
javac -d out $(find src/main/java -name '*.java') && java -cp out org.lld.Main
# -> ALL CHECKS PASSED (19 assertions).
```

---

## 1. How to attack a machine-coding problem (the meta-process)

Do these in order — narrate each out loud so the interviewer follows your thinking:

1. **Restate the contract.** The three method signatures ARE the spec. Copy them verbatim
   into an interface first. Getting `String createBill(...)` returning `"B1"` (not `int`) right
   is worth more than any pattern.
2. **List the nouns → entities, the verbs → services.** Nouns: Customer, Bill, Item, DiscountCode,
   Level. Verbs: create, applyDiscount, pay. This falls straight out of the problem text.
3. **Find the one hard rule and design around it.** Here it's *"applying a code re-evaluates all
   applied codes"* with a strict order. That single sentence dictates the whole design (see §3).
4. **Pick the smallest set of patterns that fit — don't force patterns.** Strategy + Facade here.
   Naming a pattern you don't need is a red flag to interviewers.
5. **Write a self-checking `main` with the given examples.** This is your regression net; run it
   after every change. It's also what you demo at the end.
6. **Talk about extensions/edge cases you deliberately left out.** Shows seniority (§7).

---

## 2. Design patterns used

| Pattern | Where | Why it fits |
|---|---|---|
| **Strategy** | `DiscountStrategy` + `Percentage/Flat/Redeem` impls | Each discount phase is an interchangeable algorithm over the same input. New discount type = new class, no edits to existing ones (Open/Closed). |
| **Facade** | `BillingSystem` | Gives the client three coarse operations and hides the entities, the id sequence, and the discount engine behind them. |
| **Pipeline / Chain (light)** | `DiscountEngine` runs an ordered `List<DiscountStrategy>` | The spec's *computation order* becomes data (list order), not tangled if/else. |
| **Factory method** | `Item.parse`, `DiscountCode.fromString`, `CustomerLevel.fromPoints` | Centralises parsing/validation and the "string ↔ enum ↔ range" mapping in one place each. |
| **Rich domain model** (anti-anemic) | behaviour on `Customer` (`settlePoints`, `getLevel`) and `Bill` (`applyCode`, `markPaid`) | Invariants live with the data they guard, keeping the service thin. |
| **Dependency Injection** | `DiscountEngine` injected into `BillingSystem` ctor | Swappable/mockable engine → testable (Dependency Inversion). |

> Why **Strategy per _phase_** (percentage/flat/redeem), not per _code_ (P10/P20/…)?
> The rules — "highest percentage wins", "flat only if subtotal ≥ 500", strict ordering — are
> about how discount *types compose*, not about individual codes. One strategy per phase models
> that directly; per-code strategies would need an extra coordinator to pick the max percent
> anyway. Adding P30 is still just an enum line, because the percentage strategy is data-driven.

---

## 3. THE key insight: store codes, recompute — never mutate a running total

The original attempt mutated `bill.payableAmount` at each `applyDiscount` and tracked booleans
like `isP10Discount`. That is the source of almost every bug in this problem: re-evaluation,
idempotency, and "FLAT100 was applied but subtotal too low" all become special cases.

Instead:
- `Bill` stores only **the subtotal** and a **`Set<DiscountCode>` of applied codes**.
- The **payable is never stored** — `DiscountEngine.compute()` recomputes it from scratch
  (`subtotal → percentage → flat → redeem → clamp≥0`) every single time it's needed.

Consequences (all bugs that just *disappear*):
- **Idempotency** = `Set.add` (dedupe for free).
- **Re-evaluation** = there's nothing to re-evaluate; we always compute fresh.
- **`applyDiscount` and `payBill` can never disagree** — one source of truth for price.
- **Ineffective codes** (FLAT100 under threshold) need no special handling — recompute just
  doesn't subtract them.

This "derive, don't store" principle is the single most important thing to articulate in the
interview.

---

## 4. Architecture / layering

```
                 ┌─────────────────────────────────────────┐
  client  ─────► │  BillingService (interface)             │   <- exact contract
                 │      └ BillingSystem (Facade)            │   <- validation, ids, state
                 └───────────────┬─────────────────────────┘
                                 │ delegates pricing to
                                 ▼
                 ┌─────────────────────────────────────────┐
                 │  DiscountEngine  (ordered pipeline)      │
                 │   Percentage → Flat → Redeem strategies  │   <- pure discount math
                 │   via DiscountContext (scratch state)    │
                 └───────────────┬─────────────────────────┘
                                 │ reads/writes
                                 ▼
                 ┌─────────────────────────────────────────┐
                 │  Entities: Customer, Bill, Item          │   <- facts + invariants
                 │  Enums: DiscountCode/Type, Level, Status │
                 └─────────────────────────────────────────┘
```

Rule of thumb for "where does this logic go?":
- **arithmetic of a discount** → a `DiscountStrategy`
- **order of discounts** → `DiscountEngine` (the list)
- **point/level rules** → `Customer` / `CustomerLevel`
- **validation, id generation, OPEN→PAID transition, receipt string** → `BillingSystem`
- **parsing a cart line** → `Item.parse`

If a method has both an `if` for validation and a `*` for math, it's doing two jobs — split it.

---

## 5. Build order (what to type, in what sequence)

1. `BillingService` interface — copy the 3 signatures verbatim. Locks the contract.
2. Enums: `DiscountType`, `DiscountCode` (data-driven), `CustomerLevel.fromPoints`, `BillStatus`.
3. `Item` record + `parse()` — get the `split("\\|")` and validation right early.
4. `Customer`, `Bill` — facts + tiny behaviour methods, **no** payable field on Bill.
5. `DiscountContext` + `DiscountStrategy` + the 3 strategies — the actual discount math, in
   isolation, before wiring anything.
6. `DiscountEngine` — the ordered pipeline + final clamp.
7. `BillingSystem` — wire the maps, id sequence, and the 3 methods.
8. `Main` — replay all examples, assert exact outputs, run continuously.

Rough budget for a 60–75 min round: steps 1–4 in ~20 min, 5–6 in ~20 min, 7 in ~15 min,
8 + debugging in the remainder.

---

## 6. Correctness traps in THIS problem (call these out)

- **`split("|")` is a regex** — `|` means "alternation", so it splits into every character.
  Must be `split("\\|")`. Use limit `-1` so `"pen|10|"` is rejected, not silently truncated.
- **Money must be `long`.** One line can be `1e9 * 1e6 = 1e15` → overflows `int`. Never `float`
  for currency.
- **Percentage is off the _subtotal_**, floored: `subtotal * percent / 100` (integer division).
- **Redeem cap uses the _running_ payable** (after % and flat), so REDEEM must run last.
- **Points deducted only on successful payment** — compute redeemed amount at `applyDiscount`
  time, but only commit it in `payBill`. A failed pay must not touch points (Example 3).
- **`payBill` amount must match _exactly_** — `!=`, not `>=`.
- **Unknown discount code ≠ error** — it's ignored and you return the current payable (`-1` is
  only for invalid/paid bill).

---

## 7. What to say about extensions (seniority signals)

- **Concurrency:** currently single-threaded (fine for the round). To make it safe I'd make the
  id sequence an `AtomicLong` and guard the OPEN→PAID transition (compare-and-set on status) so a
  bill can't be paid twice under a race.
- **Multiple open bills reserving the same points:** with two open bills both using REDEEM, both
  could "reserve" the same balance since points aren't deducted until pay. I'd clarify the intended
  semantics with the interviewer, then either reserve points at apply-time or re-validate at pay-time.
- **Persistence:** the two `Map`s sit behind the facade; swapping them for a `CustomerRepository` /
  `BillRepository` interface (Repository pattern) is a localised change — the engine/strategies
  don't care.
- **Config-driven discounts:** because codes are data on the enum, moving them to a config/DB and
  registering strategies by `DiscountType` would let ops add codes without a deploy.
- **Testing:** the engine is pure and injected, so strategies unit-test trivially without the facade.

---

## 8. SOLID mapping (quick recall)

- **S** — strategies do one discount; facade orchestrates; enums own their rule.
- **O** — new discount code = enum line; new discount *type* = new strategy, no edits elsewhere.
- **L** — every `DiscountStrategy` is substitutable in the pipeline.
- **I** — `BillingService` exposes only the 3 operations clients need.
- **D** — facade depends on the `DiscountStrategy` abstraction and an injected engine, not concretes.
```
