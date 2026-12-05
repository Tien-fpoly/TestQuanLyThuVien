package Utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public class JpaUtils {

    private static EntityManagerFactory factory;

    public static EntityManager getEntityManager() {

        if (factory == null || !factory.isOpen()) {
            Map<String, String> overrides = new HashMap<>();

            String dbPassword = System.getProperty("jakarta.persistence.jdbc.password");
            if (dbPassword == null || dbPassword.isEmpty()) {
                dbPassword = System.getenv("DB_PASSWORD");
            }
            if (dbPassword != null && !dbPassword.isEmpty()) {
                overrides.put("jakarta.persistence.jdbc.password", dbPassword);
            }

            factory = Persistence.createEntityManagerFactory(
                    "QuanLyThuVien_final",
                    overrides.isEmpty() ? null : overrides
            );
        }

        return factory.createEntityManager();
    }

    public static void shutDown() {

        if (factory != null && factory.isOpen()) {
            factory.close();
        }

        factory = null;
    }

}
