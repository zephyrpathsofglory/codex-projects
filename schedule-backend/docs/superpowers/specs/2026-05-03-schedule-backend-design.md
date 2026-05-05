# Schedule Backend Design

Build a Java 21 Spring Boot 3.5.9 backend with Maven, MyBatis-Plus, MyBatis-Plus-Join, H2-backed tests, JUnit 5, Mockito, MockWebServer, and JaCoCo coverage enforcement.

The service exposes REST CRUD APIs for users, groups, fixed shifts, and schedules. Controllers read `X-User-Id` for update and delete authorization. Group changes are allowed for the owner or members. Schedule changes are allowed for the creator, first responsible man, second responsible man, or admins.

Schedule creation has a batch endpoint. A request first chooses `scheduleType`: `GROUP` requires `groupId` and `groupCode`; `PRODUCT` requires `productTreeLevel`, `productTreeCode`, and `productTreeName`. Then it chooses `shiftType`: `FLEX` accepts explicit start/end datetime durations, while `FIXED` accepts dates and a preset fixed shift. Fixed shifts contain one or more non-overlapping periods. The fixed batch flow expands every selected date and period into a schedule row.

Array-like fields are stored as JSON strings through MyBatis type handlers. Detail queries use MyBatis-Plus-Join wrappers for joined read models.
