---
name: scaffold-day
description: Scaffold an Advent of Code day in this repository without solving it. Use whenever the user asks to prepare, scaffold, set up, or start an AoC day, including phrases like "prepare this repo for day 3", "scaffold the next puzzle", "set up tomorrow's Advent of Code", or "start day 5 of 2026". This skill creates the branch, input file, solution stubs, and example tests only; it must not implement or hint at the puzzle solution.
---

# Scaffold an Advent of Code Day

The goal is to leave the repository ready for the user to solve the puzzle themselves.

## Automation compliance

The bundled fetcher follows the [r/adventofcode automation guidelines](https://www.reddit.com/r/adventofcode/wiki/faqs/automation/):

- Inputs are cached after the first download. `--force` refreshes one manually.
- Puzzle text is cached for five minutes, so reruns do not repeat requests. `--refresh-puzzle` forces a fresh copy, for example after part 2 unlocks.
- Requests are throttled per request type to at most one every two minutes. If the fetcher reports a throttle, wait the stated time; do not bypass it.
- The `User-Agent` is built from the `origin` remote URL and `git config user.email`.
- The fetcher never submits answers.

Do not call the fetcher in a loop or on a schedule.

## Guardrails

- **Do not solve the puzzle.** Create only stubs and tests. Do not add parsing, helpers, formulas, algorithms, comments describing the approach, or hints.
- **Do not invent tests.** Add only examples with concrete inputs and expected results printed in the puzzle. If an example has no concrete expected value, skip it.
- **Do not overwrite user work.** If the target solution, test, or input already exists, stop and ask before changing it.
- **Do not commit or push** unless the user explicitly asks.
- **Stop and ask** if the working tree is dirty, the target branch already exists, or the target year module is missing. These cases could mix unrelated work or invent project structure.

## 1. Work out the target year and day

Use the year and day the user gives when both are explicit.

If the user gives only a day, use the latest year directory in the repository. A year directory is a four-digit directory containing `build.gradle.kts`.

If the user says "next puzzle", "next day", or similar:

1. Use the latest year directory.
2. Find the highest-numbered `DayNN.kt` in that year's main sources.
3. Add one. If there are no days yet, start at day 1.
4. If the result is past day 25, ask the user which year and day they mean.

Validate that the day is between 1 and 25. If the target module does not exist, ask before creating it.

## 2. Check the repository state

Run these checks before creating anything:

```bash
git status --porcelain
git branch --list "<year>/<day>"
```

Use zero-padded day numbers in branch and file names: `2026/02`, `Day02.kt`, `Day02Test.kt`.

If `git status --porcelain` prints anything, stop and ask how to proceed. If the branch already exists, stop and ask whether to switch to it or choose another name. Also check that the target `DayNN.kt` and `DayNNTest.kt` do not already exist.

Create the branch from `main`:

```bash
git switch -c "<year>/<day>" main
```

If the repository's recent branches use a different naming pattern for that year, follow the established pattern instead of forcing `<year>/<day>`.

## 3. Fetch the puzzle and input

Run the bundled fetcher from the repository root:

```bash
python3 .agents/skills/scaffold-day/scripts/fetch_puzzle.py <year> <day>
```

It prints the puzzle title, whether part 2 is unlocked, the path to the cached plain-text puzzle, and the input path. It writes the input to:

```text
<year>/src/main/resources/Day<NN>.txt
```

The input is gitignored, so leave it untracked.

If the script reports that the session cookie is missing or expired, ask the user to refresh `.secrets/aoc-session-cookie`. Do not attempt another authentication route or ask for the cookie in chat.

The script stops before making a request if it cannot infer the repository URL from the `origin` remote or the email address from `git config user.email`. Ask the user to configure them; do not hard-code either value.

If the input file already exists, the script preserves it unless `--force` is passed. Do not pass `--force` without the user asking.

If part 2 was locked on a previous run and has since unlocked, rerun with `--refresh-puzzle` after the throttle window to get the current puzzle page.

## 4. Read the puzzle text

Read the plain-text file printed by the fetcher. Extract:

- The puzzle title.
- Every part 1 example with a concrete input and expected answer.
- Whether part 2 is unlocked, and if so, every part 2 example with a concrete input and expected answer.

Do not work out the solution while reading. The examples are test data, not implementation guidance.

## 5. Create the solution stub

Create `<year>/src/main/kotlin/dev/dc/aoc/y<YY>/Day<NN>.kt` using the two-digit year in the package:

```kotlin
package dev.dc.aoc.y<YY>

import dev.dc.aoc.data.getInput

object Day<NN> {
    fun part1(input: String): Int = TODO("Not implemented")

    fun part2(input: String): Int = TODO("Not implemented")
}

suspend fun main() {
    val input = getInput(<year>, <day>)
    println(Day<NN>.part1(input))
    println(Day<NN>.part2(input))
}
```

Replace every placeholder. Leave the bodies as `TODO`. Do not add a `parse` function, constants, helpers, or sample logic.

## 6. Create the tests

Create `<year>/src/test/kotlin/dev/dc/aoc/y<YY>/Day<NN>Test.kt`.

Use the style already used in the repository: `kotlin.test.Test` and `kotlin.test.assertEquals`. Add one test method per unlocked part:

```kotlin
package dev.dc.aoc.y<YY>

import kotlin.test.Test
import kotlin.test.assertEquals

class Day<NN>Test {
    @Test
    fun part1() {
        assertEquals(<expected>, Day<NN>.part1("<example input>"))
    }
}
```

For multiline example inputs, use `"""...""".trimIndent()`. Keep each example input exactly as published. If part 2 is locked, do not add a `part2` test method. If part 2 is unlocked, add it with its published examples.

If an example has no concrete expected answer, omit it rather than guessing. Mention any omissions in the final report.

## 7. Verify the scaffold

Compile the module's tests, but do not run them as if they should pass:

```bash
./gradlew :<year>:compileTestKotlin
```

The tests are expected to fail until the user implements the stubs. If compilation fails, fix the scaffold before reporting.

## 8. Report back

State:

- The branch name.
- The files created.
- The puzzle title.
- Which parts have tests, and whether part 2 is still locked.
- That the tests intentionally fail until the user implements the stubs.
- That the changes are uncommitted.

Do not include solution ideas, formulas, or an implementation plan.
