package il.ac.braude.parking.server.persistence;

import il.ac.braude.parking.common.ParkingSpotDTO;
import il.ac.braude.parking.server.ParkingSpotRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;
import jakarta.persistence.TypedQuery;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Hibernate / JPA implementation of ParkingSpotRepository (Exercise 7).
 *
 * Notice the Dependency Inversion Principle (DIP):
 * - Implements the exact same ParkingSpotRepository interface as JdbcParkingSpotRepository.
 * - SmartCampusServer, parking-common, and parking-client (JavaFX 25 GUI) require ZERO changes!
 */
public class JpaParkingSpotRepository implements ParkingSpotRepository {

    /**
     * TODO 2a: Query all parking spots in a zone using parameterized JPQL and map to ParkingSpotDTO.
     * Steps:
     * 1. Open an EntityManager with try (EntityManager em = JpaUtil.createEntityManager()).
     * 2. Create a TypedQuery<ParkingSpotEntity> for:
     *    "SELECT p FROM ParkingSpotEntity p WHERE p.zoneName = :zone ORDER BY p.spotId"
     * 3. Set parameter "zone" to zoneName, execute query.getResultList(), and map each entity
     *    via ParkingSpotEntity::toDto before closing the EntityManager.
     */
    @Override
    public List<ParkingSpotDTO> findByZone(String zoneName) throws SQLException {
        // TODO 2a: Implement parameterized JPQL query and map entities to DTOs
        try (EntityManager em = JpaUtil.createEntityManager()) {
            TypedQuery<ParkingSpotEntity> query = em.createQuery(
                    "SELECT p FROM ParkingSpotEntity p WHERE p.zoneName = :zone ORDER BY p.spotId",
                    ParkingSpotEntity.class);
            query.setParameter("zone", zoneName);
            // Convert to DTOs while the EntityManager is still open
            return query.getResultList().stream().map(ParkingSpotEntity::toDto).toList();
        }
    }

    /**
     * TODO 2b: Find a single parking spot by primary key using EntityManager.find(...) and map to DTO.
     * Hint:
     *   try (EntityManager em = JpaUtil.createEntityManager()) {
     *       ParkingSpotEntity entity = em.find(ParkingSpotEntity.class, spotId);
     *       return Optional.ofNullable(entity).map(ParkingSpotEntity::toDto);
     *   }
     */
    @Override
    public Optional<ParkingSpotDTO> findById(String spotId) throws SQLException {
        // TODO 2b: Implement em.find(...) and convert to Optional<ParkingSpotDTO>
        try (EntityManager em = JpaUtil.createEntityManager()) {
            ParkingSpotEntity entity = em.find(ParkingSpotEntity.class, spotId);
            return Optional.ofNullable(entity).map(ParkingSpotEntity::toDto);
        }
    }

    /**
     * TODO 3: Reserve a parking spot inside a JPA Transaction using Hibernate @Version Optimistic Locking!
     * Steps:
     * 1. Open EntityManager em = JpaUtil.createEntityManager() and obtain EntityTransaction tx = em.getTransaction().
     * 2. Call tx.begin().
     * 3. Load ParkingSpotEntity entity = em.find(ParkingSpotEntity.class, spotId).
     * 4. If entity == null || !entity.isAvailable() || entity.getVersion() != expectedVersion:
     *    -> tx.rollback(); return Optional.empty();
     * 5. Update the managed entity fields (Hibernate Dirty Checking):
     *    -> entity.setStatus("RESERVED");
     *    -> entity.setReservedBy(studentId);
     *    (Do NOT manually increment version! Hibernate increments @Version automatically on commit.)
     * 6. Call tx.commit() and return Optional.of(entity.toDto()).
     * 7. Catch (OptimisticLockException | RollbackException conflictEx):
     *    -> if (tx.isActive()) tx.rollback();
     *    -> return Optional.empty(); (SmartCampusServer converts empty Optional into ResponseStatus.CONFLICT!)
     */
    @Override
    public Optional<ParkingSpotDTO> reserveSpot(String spotId, String studentId, int expectedVersion) throws SQLException {
        // TODO 3: Implement transactional reservation with @Version optimistic locking
        try (EntityManager em = JpaUtil.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                ParkingSpotEntity entity = em.find(ParkingSpotEntity.class, spotId);
                if (entity == null || !entity.isAvailable() || entity.getVersion() != expectedVersion) {
                    tx.rollback();
                    return Optional.empty();
                }
                // Dirty checking: just change the managed entity, Hibernate writes the UPDATE on commit.
                // No setVersion(...) here: @Version adds "AND version = ?" and increments it automatically.
                entity.setStatus("RESERVED");
                entity.setReservedBy(studentId);
                tx.commit(); // UPDATE parking_spots SET ..., version=2 WHERE spot_id=? AND version=1
                return Optional.of(entity.toDto());
            } catch (OptimisticLockException | RollbackException conflictEx) {
                // Another transaction changed the row first -> SmartCampusServer turns empty into CONFLICT
                if (tx.isActive()) {
                    tx.rollback();
                }
                return Optional.empty();
            }
        }
    }

    /**
     * TODO 4a: Release a reserved parking spot inside a JPA Transaction.
     * Steps:
     * 1. Begin EntityTransaction inside try (EntityManager em = JpaUtil.createEntityManager()).
     * 2. Load entity = em.find(ParkingSpotEntity.class, spotId).
     * 3. If entity == null || !"RESERVED".equals(entity.getStatus()) || !studentId.equals(entity.getReservedBy()):
     *    -> tx.rollback(); return Optional.empty();
     * 4. Set entity.setStatus("AVAILABLE") and entity.setReservedBy(null).
     * 5. Call tx.commit() (Hibernate increments @Version automatically) and return Optional.of(entity.toDto()).
     * 6. Catch (OptimisticLockException | RollbackException ex) -> rollback if active & return Optional.empty().
     */
    @Override
    public Optional<ParkingSpotDTO> releaseSpot(String spotId, String studentId) throws SQLException {
        // TODO 4a: Implement transactional spot release via JPA dirty checking
        try (EntityManager em = JpaUtil.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                ParkingSpotEntity entity = em.find(ParkingSpotEntity.class, spotId);
                if (entity == null || !"RESERVED".equals(entity.getStatus())
                        || !studentId.equals(entity.getReservedBy())) {
                    tx.rollback();
                    return Optional.empty();
                }
                entity.setStatus("AVAILABLE");
                entity.setReservedBy(null);
                tx.commit(); // Hibernate increments @Version automatically (e.g. 2 -> 3)
                return Optional.of(entity.toDto());
            } catch (OptimisticLockException | RollbackException conflictEx) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                return Optional.empty();
            }
        }
    }

    /**
     * TODO 4b: Reset all spots to AVAILABLE (version = 1) using a bulk JPQL UPDATE inside a transaction.
     * Note: Bulk JPQL UPDATE executes directly in MySQL bypassing the 1st-level Persistence Context,
     * which is safe here because we open and close a dedicated EntityManager.
     * Hint:
     *   tx.begin();
     *   em.createQuery("UPDATE ParkingSpotEntity p SET p.status = 'AVAILABLE', p.reservedBy = NULL, p.version = 1")
     *     .executeUpdate();
     *   tx.commit();
     */
    @Override
    public void resetAllSpotsForTesting() throws SQLException {
        // TODO 4b: Implement bulk JPQL reset inside an EntityTransaction
        try (EntityManager em = JpaUtil.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            // Bulk UPDATE goes straight to MySQL (skips the Persistence Context), so setting version = 1 here is fine
            em.createQuery("UPDATE ParkingSpotEntity p SET p.status = 'AVAILABLE', p.reservedBy = NULL, p.version = 1")
                    .executeUpdate();
            tx.commit();
        }
    }
}
