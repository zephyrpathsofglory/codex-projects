# Schedule Frontend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a separate Vue 3 frontend for managing users, groups, fixed shifts, and batch schedules against the Spring backend.

**Architecture:** Vite owns the build. The app uses typed API functions, small Vue views for each resource, and shared schedule request-building utilities that are tested with Vitest.

**Tech Stack:** Vue 3, TypeScript, Vite, Vitest, Lucide Vue icons, native fetch.

---

### Task 1: Red Tests And Project Config

**Files:**
- Create: `package.json`
- Create: `vite.config.ts`
- Create: `tsconfig.json`
- Create: `src/test/schedulePayload.test.ts`
- Create: `src/test/apiClient.test.ts`

- [ ] Write tests for fixed/flex schedule request payload construction.
- [ ] Write tests that mutating API calls include `X-User-Id`.
- [ ] Run `npm test -- --run` and confirm tests fail because implementation files do not exist.

### Task 2: Types, API Client, And Request Builder

**Files:**
- Create: `src/types/domain.ts`
- Create: `src/api/client.ts`
- Create: `src/utils/schedulePayload.ts`

- [ ] Implement domain interfaces matching the backend DTOs.
- [ ] Implement API helpers for users, groups, fixed shifts, and schedules.
- [ ] Implement schedule batch payload builders.
- [ ] Run `npm test -- --run` and confirm tests pass.

### Task 3: Vue Application

**Files:**
- Create: `index.html`
- Create: `src/main.ts`
- Create: `src/App.vue`
- Create: `src/components/AppShell.vue`
- Create: `src/views/UsersView.vue`
- Create: `src/views/GroupsView.vue`
- Create: `src/views/FixedShiftsView.vue`
- Create: `src/views/SchedulesView.vue`
- Create: `src/styles.css`

- [ ] Implement the operations UI with resource forms and list refresh actions.
- [ ] Implement schedule batch creation UI for group/product and flex/fixed modes.
- [ ] Run `npm run build` to verify TypeScript and production build.
