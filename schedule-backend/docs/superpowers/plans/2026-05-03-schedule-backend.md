# Schedule Backend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a tested Spring Boot backend for users, groups, fixed shifts, and complex schedule batch creation.

**Architecture:** The app uses controller-service-mapper layers. MyBatis-Plus handles CRUD persistence, MyBatis-Plus-Join handles detail joins, and service classes own validation, batch expansion, and authorization.

**Tech Stack:** Java 21, Spring Boot 3.5.9, Maven, MyBatis-Plus, MyBatis-Plus-Join, H2, JUnit 5, Mockito, MockMvc, MockWebServer, JaCoCo.

---

### Task 1: Project Skeleton And Red Tests

**Files:**
- Create: `pom.xml`
- Create: `src/test/java/com/example/schedule/ScheduleBatchCreationTest.java`
- Create: `src/test/java/com/example/schedule/PermissionServiceTest.java`
- Create: `src/test/java/com/example/schedule/ExternalUserClientTest.java`

- [ ] Write tests for fixed-shift period overlap validation, fixed and flex schedule batch expansion, group and schedule permission checks, and MockWebServer-backed external user lookup.
- [ ] Run `mvn test` and confirm failure because production classes are missing.

### Task 2: Domain, DTOs, And Mappers

**Files:**
- Create domain classes under `src/main/java/com/example/schedule/model`
- Create request/response DTOs under `src/main/java/com/example/schedule/dto`
- Create mapper interfaces under `src/main/java/com/example/schedule/mapper`
- Create JSON list type handlers under `src/main/java/com/example/schedule/typehandler`
- Create H2 schema under `src/main/resources/schema.sql`

- [ ] Implement entities for `UserEntity`, `GroupEntity`, `FixedShift`, `FixedShiftPeriod`, and `ScheduleEntity`.
- [ ] Implement batch request DTOs for `FLEX` and `FIXED` creation.
- [ ] Run targeted tests and confirm compile progresses to service failures.

### Task 3: Services And Controllers

**Files:**
- Create service classes under `src/main/java/com/example/schedule/service`
- Create controllers under `src/main/java/com/example/schedule/controller`
- Create exception handling under `src/main/java/com/example/schedule/api`
- Create application class and configuration files

- [ ] Implement CRUD, validation, batch expansion, fixed-shift overlap rejection, authorization checks, and external user client.
- [ ] Run `mvn test` and make service and controller tests pass.

### Task 4: Coverage And Verification

**Files:**
- Modify: `pom.xml`

- [ ] Configure JaCoCo to enforce line coverage above 80%.
- [ ] Run `mvn test` and confirm test success plus coverage threshold success.
