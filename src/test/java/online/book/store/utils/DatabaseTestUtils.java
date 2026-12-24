package online.book.store.utils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

public class DatabaseTestUtils {
    private DatabaseTestUtils() {
    }

    public static void executeSqlScript(
            DataSource dataSource,
            String... scriptPaths
    ) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(true);

            for (String scriptPath : scriptPaths) {
                ScriptUtils.executeSqlScript(
                        connection,
                        new ClassPathResource(scriptPath)
                );
            }
        }
    }

}
