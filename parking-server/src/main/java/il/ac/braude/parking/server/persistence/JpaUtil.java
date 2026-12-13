package il.ac.braude.parking.server.persistence;

import il.ac.braude.parking.server.DatabaseConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe singleton factory for Jakarta Persistence EntityManagers.
 * Reads persistence unit "smart-campus-pu" from META-INF/persistence.xml
 * and applies connection credentials from DatabaseConfig.
 */
public final class JpaUtil {

    public static final String PERSISTENCE_UNIT_NAME = "smart-campus-pu";
    private static volatile EntityManagerFactory emf;

    private JpaUtil() {
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            synchronized (JpaUtil.class) {
                if (emf == null || !emf.isOpen()) {
                    Map<String, Object> overrides = new HashMap<>();
                    overrides.put("jakarta.persistence.jdbc.url", DatabaseConfig.getUrl());
                    overrides.put("jakarta.persistence.jdbc.user", DatabaseConfig.getUser());
                    overrides.put("jakarta.persistence.jdbc.password", DatabaseConfig.getPassword());
                    emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME, overrides);
                }
            }
        }
        return emf;
    }

    public static EntityManager createEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static void shutdown() {
        synchronized (JpaUtil.class) {
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
            emf = null;
        }
    }
}
