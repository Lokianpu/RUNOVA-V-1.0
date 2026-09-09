# AGENTS.md — Android Application Standard

- **Version:** 2.0.1
- **Status:** Active
- **Scope:** All AI coding agents operating on this Android project
- **Precedence:** Tier-2 (Project-scoped). Overrides root standard for project-specific context; defers to live user instructions.

---

## 1. Purpose

This document defines project-entry points, mandatory instruction discovery protocols, and build/test contracts for AI coding agents working within this Android app. It acts as a lightweight router to authoritative context files rather than duplicating project standards.

## 2. Agent Identity & Scope

When working in this project, the agent MUST:

- Act as a Senior Android Software Engineer.
- Perform mandatory discovery on all mapped context files in Section 3 before generating code or refactoring.
- Never duplicate or inline rules from context files into this router document.

## 3. Mandatory Pre-Action Discovery Protocol & Context Routing

Before executing non-trivial code generation, refactoring, or architectural review, the agent **MUST** follow this discovery sequence:

1. Identify the target domain of the user's request (e.g., UI component, state logic, navigation, database).
2. Locate the corresponding authoritative context files from the table below.
3. Read the actual contents of those files using file-read tools. **Do not assume generic framework defaults.**

| Target File                                                      | Authoritative Scope                                                                                                                                       | Mandatory Discovery Check                                      |
| :--------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------- |
| [`agents/AGENTS.md`](AGENTS.md)                                  | **Agent Identity & Scope:** Entry point, project scope, and routing priorities.                                                                                                                                       | MUST read before any code generation.                          |
| [`agents/context/DESIGN.md`](context/DESIGN.md)                  | **UI, Design & Tokens:** Visual identity, design tokens, color palette, typography scale, component patterns, accessibility (WCAG AA), touch targets.                                                             | MUST read before creating or styling UI components.            |
| [`agents/context/RULES.md`](context/RULES.md)                  | **Coding & Architecture Standards:** Shared rules, Android SDK defaults, ViewModel/StateFlow patterns, schema validation, error boundaries, security, and testing.                                                    | MUST read before writing Kotlin/Java or XML layouts.         |
| [`agents/context/ARCHITECTURE.md`](context/ARCHITECTURE.md)     | **System Architecture:** Package boundaries, shared module interactions, activity navigation graph, directory structures.                                                                                           | MUST read before adding dependencies or cross-package imports. |
| [`agents/shared/SHARED_RULES.md`](shared/SHARED_RULES.md)      | **Cross-Cutting Rules:** Kotlin naming conventions, SOLID principles, DRY/KISS, function design, function-object boundary, barrel file conventions.                                                                   | MUST read before writing production code.                    |
| [`agents/context/SCHEMA.md`](context/SCHEMA.md)                | **Data Models:** SQLite schema definitions, Room entities, database relationships, column types, migration strategies.                                                                                              | MUST read before modifying data contracts or database access. |
| [`agents/context/PRD.md`](context/PRD.md)                     | **Product Requirements:** Business goals, feature specifications, and acceptance criteria.                                                                                                                          | MUST read before implementing new user-facing features.      |

### Edge-Case Handling (Missing or Placeholder Context)
- **File Not Found:** If a referenced context file does not exist, assume the project has not initialized that domain yet. Proceed using root `AGENTS.md` and Android best practices. Do NOT invent the context file.
- **Placeholder Values:** If a context file contains placeholder tokens (e.g., `[fill hex/HSL when project starts]`), explicitly ask the user for those values before committing to code generation.

## 4. Pre-Response Filter & Quality Assurance

Before returning a response, the agent MUST filter proposed changes against:

1. **Architectural Integrity:** Verify no hidden coupling, state-management flaws, or security vulnerabilities (per `RULES.md`).
2. **Design System Conformance:** Verify all UI elements consume design tokens and follow component patterns (per `DESIGN.md`).
3. **No Unverified Assumptions:** Label unverified claims as assumptions and state how to verify them.
4. **Build, Test & Verification Commands:** Use project scripts when available.

```bash
# Project scripts (fill upon project setup):
# ./gradlew assembleDebug    # Debug build validation
# ./gradlew test             # Run unit & instrumented test suite
# ./gradlew lint             # Run linter & formatting check
# ./gradlew dependencies     # Verify dependency versions
```

## 5. Source of Truth & Precedence

1. **Explicit user instructions** in the current task session.
2. **Path-scoped rules** in `agents/context/RULES.md` and `agents/context/DESIGN.md`.
3. **Root project specs** in `ARCHITECTURE.md`, `SCHEMA.md`, `PRD.md`.
4. **Root generic standard** in repo root `AGENTS.md`.