# Smart Campus Parking - Exercise 7 Submission

## Team Details
* **Student 1:** Dawlan Abuzeed | 214049785
* **Student 2:** Mohamad Dabdoub | 214030090
* **GitHub Repository:** https://github.com/dawlanabuzeed/Ex7_SmartCampus_JPA
* **Course:** 61756 - Software Engineering Methods, Braude College of Engineering, Karmiel

## 4-Layer Architecture Over Hibernate / JPA
* **Layer 1 (`ocsf.*`) + Layer 2 (`braude-ocsf-plus`):** Standalone reusable communication framework (untouched).
* **Layer 3 (`parking-common`):** Pure immutable `Serializable` DTO records (`ParkingSpotDTO`, `ReserveSpotRequest`, `ReleaseSpotRequest`) — zero Hibernate dependencies.
* **Layer 3 (`parking-server` -> `persistence`):** `ParkingSpotEntity` (`@Entity`, `@Table("parking_spots")`, `@Version`) + `JpaParkingSpotRepository` implementing `ParkingSpotRepository` (Dependency Inversion Principle), keeping `SmartCampusServer` 100% unchanged.
* **Layer 4 (`parking-client`):** Modern `JavaFX 25` + `AtlantaFX 3.0.0` GUI (`ParkingBoardController` + `ParkingClientService`) running seamlessly over the new JPA backend with zero client edits.

## Build & Run Instructions
1. Execute `ex7/sql/schema.sql` on MySQL 8.0+ (port `3306`) to initialize `smart_campus_parking.parking_spots`.
2. Open `ex7/pom.xml` in IntelliJ IDEA Ultimate (BellSoft Liberica Full JDK 25) and click **Sync All Maven Projects** (`Ctrl + Shift + O`).
3. Run all 5 JUnit 5 suites (`18/18` tests): `OcsfPlusFrameworkTest` (1/1), `JpaParkingSpotRepositoryTest` (5/5), `ParkingServerIntegrationTest` (5/5 over JPA), `ParkingClientServiceTest` (2/2), and `ParkingBoardControllerTest` (5/5).
4. Live demo (`Run -> Run...`): Start `1. SmartCampusServer (Port 5555)` (watch Hibernate SQL logs in console) + `2. JavaFX Client - Student 1 (S-1001)` + `3. JavaFX Client - Student 2 (S-2002)`.

## Verification Checklist
- [x] `OcsfPlusFrameworkTest` (1/1) - PASSED
- [x] `JpaParkingSpotRepositoryTest` (5/5, including AI-generated `test05`) - PASSED
- [x] `ParkingServerIntegrationTest` (5/5 end-to-end over JPA) - PASSED
- [x] `ParkingClientServiceTest` (2/2) + `ParkingBoardControllerTest` (5/5) - PASSED

## AI Usage Notes
* **AI Workflow #1 (Station 3):** AI review of `JpaParkingSpotRepository.reserveSpot(...)` — `EntityTransaction`, dirty checking, `@Version` optimistic locking, why both `OptimisticLockException` and `RollbackException` are caught, and that try-with-resources closes the `EntityManager` on every path.
* **AI Workflow #2 (Station 5):** `test05_staleVersionAndEntityNonSerializableEnforced` was generated with the AI from the manual's prompt and checked by hand before pasting (Entity not `Serializable`, DTO `Serializable`, reserve v1→v2, release v2→v3, stale reserve with version 1 rejected, row unchanged at `AVAILABLE` / version 3).
