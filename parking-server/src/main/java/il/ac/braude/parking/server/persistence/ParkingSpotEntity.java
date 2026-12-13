package il.ac.braude.parking.server.persistence;

import il.ac.braude.parking.common.ParkingSpotDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;

/**
 * JPA / Hibernate Entity mapped to table "parking_spots" (Server persistence layer ONLY).
 *
 * Architectural Rule (Entity vs. DTO Separation):
 * - This class is mutable, managed by Hibernate's Persistence Context, and intentionally NOT Serializable.
 * - Never send ParkingSpotEntity directly over OCSF sockets! Always convert to ParkingSpotDTO inside
 *   the repository transaction before closing the EntityManager.
 */
@Entity
@Table(name = "parking_spots")
public class ParkingSpotEntity {

    @Id
    @Column(name = "spot_id", length = 10, nullable = false)
    private String spotId;

    @Column(name = "zone_name", length = 20, nullable = false)
    private String zoneName;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "reserved_by", length = 50)
    private String reservedBy;

    // TODO 1a: Add @Version annotation above 'version' so Hibernate automatically enforces
    // Optimistic Locking (WHERE spot_id = ? AND version = ?) and increments version on commit!
    @Version
    @Column(name = "version", nullable = false)
    private int version;

    /** Required by JPA specification (protected/public no-arg constructor). */
    public ParkingSpotEntity() {
    }

    public ParkingSpotEntity(String spotId, String zoneName, String status, String reservedBy, int version) {
        this.spotId = spotId;
        this.zoneName = zoneName;
        this.status = status;
        this.reservedBy = reservedBy;
        this.version = version;
    }

    /**
     * TODO 1b: Convert this managed JPA Entity into a detached, immutable Serializable DTO record.
     * Hint: return new ParkingSpotDTO(spotId, zoneName, status, reservedBy, version);
     */
    public ParkingSpotDTO toDto() {
        // TODO 1b: Map entity fields into an immutable ParkingSpotDTO record
        return new ParkingSpotDTO(spotId, zoneName, status, reservedBy, version);
    }

    public static ParkingSpotEntity fromDto(ParkingSpotDTO dto) {
        return new ParkingSpotEntity(
                dto.spotId(),
                dto.zoneName(),
                dto.status(),
                dto.reservedBy(),
                dto.version()
        );
    }

    @Transient
    public boolean isAvailable() {
        return "AVAILABLE".equals(status);
    }

    public String getSpotId() {
        return spotId;
    }

    public void setSpotId(String spotId) {
        this.spotId = spotId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReservedBy() {
        return reservedBy;
    }

    public void setReservedBy(String reservedBy) {
        this.reservedBy = reservedBy;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParkingSpotEntity that)) return false;
        return spotId != null && spotId.equals(that.spotId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ParkingSpotEntity{spotId='" + spotId + "', zoneName='" + zoneName
                + "', status='" + status + "', reservedBy='" + reservedBy + "', version=" + version + "}";
    }
}
