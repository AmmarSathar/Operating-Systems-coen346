# COEN 346 - Assignment 1 Coding Context

## Current status
- Step 1 completed (project structure confirmed).
- Step 2 completed (`Main.java` basic launcher with `MasterThread.start()` + `join()`).
- Step 3 completed (`MasterThread` skeleton + required attributes).
- Step 4 completed (`WorkerThread` skeleton).
- Step 5 completed (Master constructor reads dataset into `String[]` with IO exception handling).
- Step 6 is **in progress** (part A added; part B not yet added).

## Files in use
- `src/Main.java`
- `src/MasterThread.java`
- `src/WorkerThread.java`
- `src/LevenshteinDistance.java` (copied from Support)
- `DataSet/vm_1.txt`

## Assignment constraints to keep
- Keep attributes exactly in Master:
  - `VulnerabilityPattern`
  - `worker_number` starts at 2
  - `Count` starts at 2
  - `Avg` starts at 0
  - `approximate_avg`
- Master reads file in constructor into `String[]`.
- Master loop:
  - launch `worker_number` workers
  - one line per worker (wrap around)
  - wait workers (`join`)
  - compute `approximate_avg = Count / number_of_lines`
  - if `(approximate_avg - Avg) / Avg > 0.2` OR `(Avg == 0 && approximate_avg > 0)`:
    - `sleep(2000)`
    - `Avg = approximate_avg`
    - `worker_number += 2`
- Worker search must be recursive sliding window.
- When acceptable change found, worker stops early and increments shared `Count`.

## Where to resume next (Step 6B)
In `MasterThread.run()`, after worker `join()` loop, add:
1. Average calculation:
   - `approximate_avg = (double) Count / logLines.length;`
2. Growth condition boolean:
   - `shouldGrow = (Avg == 0.0 && approximate_avg > 0.0) || (Avg > 0.0 && ((approximate_avg - Avg) / Avg) > 0.2);`
3. Console print for `Count`, `Avg`, `approximate_avg`.
4. If grow:
   - print message
   - `Thread.sleep(2000)`
   - `Avg = approximate_avg`
   - `worker_number += 2`
   - print new worker number
5. Else print unchanged worker number.
6. Close iteration loop and print completion message.

## After Step 6
- Step 7: implement recursive scan in `WorkerThread`:
  - extract text after `"Log:"`
  - recursive function slides window size `pattern.length()`
  - call `Calculate(pattern, window)` each step
  - check `isAcceptable_change()`
  - stop early if true
- Step 8: protect `Count` critical section (use `synchronized` method on `MasterThread.incrementCount()`).
- Step 9: compile/run and verify output transitions.
- Step 10: write report outline using OS concepts.

## Tutor mode preferences (must follow)
- Do not dump full solution at once.
- One small code block at a time (~15-40 lines).
- After each block explain:
  - what it does
  - OS concept mapping
  - what goes wrong without synchronization
- Ask 1-2 check questions before next block.

## Notes
- `LevenshteinDistance.java` currently compares equal-length strings (worker must always pass equal-length windows).
- `Main` should keep `master.join()` so program does not end prematurely.
