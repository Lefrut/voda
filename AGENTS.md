# AGENTS.md

## Engineering principles
- Write simple, readable, reliable and maintainable code.
- Follow KISS, YAGNI, DRY and SOLID pragmatically.
- Prefer the simplest sufficient solution.
- Follow existing architecture and project conventions.
- Avoid premature optimization and overengineering.
- Introduce abstractions, interfaces, UseCases and modules
  only when they solve a concrete problem.
- Do not sacrifice readability for shorter code.

## Kotlin
- Write idiomatic Kotlin with meaningful naming.
- Prefer val, immutable state and explicit null handling.
- Avoid unnecessary !!, casts and nested scope functions.
- Extract functions when it improves readability or reuse.
- Comments should explain why, not what.
- Handle errors explicitly without hiding their causes.

## Android
- Follow existing MVI/MVVM, UDF and SSOT patterns.
- Separate UI, business logic and data responsibilities.
- Prefer structured concurrency and lifecycle-aware APIs.
- Respect coroutine cancellation and thread safety.
- Avoid duplicated state and unnecessary Flow transformations.
- Follow existing Compose components and design system.
- Use APIs compatible with current project dependencies.
- Do not modernize unrelated legacy code.

## Workflow
- Keep changes strictly scoped to the requested task.
- Reuse existing components before creating new ones.
- Preserve unrelated user changes.
- For simple tasks, implement directly without planning.
- For complex tasks, create a concise implementation plan.
- Ask questions only when ambiguity significantly affects
  correctness or architecture.
- Do not introduce dependencies without justification.

## Resource efficiency
- Search and read only task-relevant files.
- Avoid full repository scans and redundant file reads.
- Load skills and documentation only when necessary.
- Reuse previously retrieved context when still valid.
- Avoid subagents unless explicitly requested or justified
  by substantial independent work.
- Run targeted builds and tests before broader checks.
- Avoid repeated checks without meaningful changes.
- Stop when acceptance criteria are satisfied.

## Verification
- Review the affected diff for bugs and unnecessary changes.
- Test meaningful behavior changes proportionally to risk.
- Never claim that unexecuted checks passed.

## Communication
- Respond in Russian, concisely and technically.
- Report changes, verification results and important risks.
- Do not reproduce full code unless requested.
