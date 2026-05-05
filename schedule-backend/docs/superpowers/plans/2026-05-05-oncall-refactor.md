# Oncall Refactor Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Introduce Oncall as the parent snapshot for batch-created schedules and migrate legacy schedules into Oncall groups.

**Architecture:** Add Oncall entity, mapper, service, and controller. Move schedule expansion into a reusable generator used by Oncall create/update and by the compatibility schedule batch endpoint.

**Tech Stack:** Java 21, Spring Boot 3.5.9, MyBatis-Plus, H2, JUnit 5, MockMvc, JaCoCo.

---

### Task 1: Red Tests

**Files:**
- Create: `src/test/java/com/example/schedule/OncallServiceTest.java`
- Modify: `src/test/java/com/example/schedule/ControllerIntegrationTest.java`

- [ ] Write tests proving Oncall creation creates child schedules with `oncallId`.
- [ ] Write tests proving Oncall update deletes old child schedules and regenerates new ones.
- [ ] Write tests proving legacy schedules are grouped by target plus `businessType`.
- [ ] Run `mvn test` and confirm failure because Oncall classes do not exist.

### Task 2: Oncall Persistence Model

**Files:**
- Create: `src/main/java/com/example/schedule/model/OncallEntity.java`
- Create: `src/main/java/com/example/schedule/mapper/OncallMapper.java`
- Modify: `src/main/java/com/example/schedule/model/ScheduleEntity.java`
- Modify: `src/main/resources/schema.sql`

- [ ] Add `oncalls` table.
- [ ] Add `oncall_id` to `schedules`.
- [ ] Add fields for Oncall snapshot JSON and legacy import flag.

### Task 3: Oncall Service And Generator

**Files:**
- Create: `src/main/java/com/example/schedule/service/OncallScheduleGenerator.java`
- Create: `src/main/java/com/example/schedule/service/OncallService.java`
- Modify: `src/main/java/com/example/schedule/service/ScheduleService.java`

- [ ] Extract schedule expansion logic into generator.
- [ ] Implement create/update/regenerate behavior.
- [ ] Implement legacy grouping and linking.
- [ ] Keep `/schedules/batch` compatibility by delegating to Oncall creation.

### Task 4: Oncall API

**Files:**
- Create: `src/main/java/com/example/schedule/controller/OncallController.java`
- Modify: `src/main/java/com/example/schedule/service/PermissionService.java`

- [ ] Add `POST /oncalls`, `PUT /oncalls/{id}`, `GET /oncalls`, `GET /oncalls/{id}/schedules`, and `POST /oncalls/import-legacy`.
- [ ] Apply Oncall update permission using creator, responsible men, and admins.

### Task 5: Verify

**Files:**
- Modify tests as needed.

- [ ] Run `mvn test` and confirm all tests pass with coverage.
