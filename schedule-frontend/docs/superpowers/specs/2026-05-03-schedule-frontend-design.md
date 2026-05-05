# Schedule Frontend Design

Build a separate Vue frontend in `G:\codex-projects\schedule-frontend`, as a sibling of the Java backend. The frontend must not place any code inside `schedule-backend`.

The app is a Vite + Vue 3 + TypeScript operations console. It exposes top-level views for users, groups, fixed shifts, and schedules. It uses a shared API client with `VITE_API_BASE_URL` and sends `X-User-Id` for mutating group and schedule calls. The schedule screen includes a batch creation flow with schedule target (`GROUP` or `PRODUCT`) and shift mode (`FLEX` or `FIXED`).

The design is compact and work-focused: dense tables, inline forms, and a right-side schedule creation panel. Fixed shift periods and flex durations are editable repeatable rows. Date entries for fixed batch creation are comma-separated for fast input, and responsible-man assignments are created per fixed-shift period.
