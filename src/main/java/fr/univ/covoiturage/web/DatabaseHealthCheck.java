package fr.univ.covoiturage.web;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sql.DataSource;

public final class DatabaseHealthCheck {
    private static final Logger LOGGER = Logger.getLogger(DatabaseHealthCheck.class.getName());
    private static final int QUERY_TIMEOUT_SECONDS = 3;

    private DatabaseHealthCheck() {
    }

    public static boolean isDatabaseUp(DataSource dataSource) {
        if (dataSource == null) {
            LOGGER.warning("Database health check failed: no data source");
            return false;
        }

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);

            try (ResultSet resultSet = statement.executeQuery("SELECT 1")) {
                return resultSet.next();
            }
        } catch (SQLException | RuntimeException exception) {
            LOGGER.log(Level.WARNING, "Database health check failed: {0}", exception.getMessage());
            return false;
        }
    }
}
