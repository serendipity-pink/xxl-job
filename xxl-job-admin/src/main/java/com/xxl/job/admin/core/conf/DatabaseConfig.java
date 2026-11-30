package com.xxl.job.admin.core.conf;

import org.apache.ibatis.mapping.DatabaseIdProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.Connection;
import java.sql.SQLException;

@Configuration
public class DatabaseConfig {

    @Bean
    public DatabaseIdProvider databaseIdProvider() {
        return dataSource -> {
            try (Connection connection = dataSource.getConnection()) {
                String product = connection.getMetaData().getDatabaseProductName();
                switch (product) {
                    case "MySQL":
                        return "mysql";
                    case "PostgreSQL":
                        return "postgresql";
                    default:
                        throw new SQLException("Unsupported database product: " + product);
                }
            }
        };
    }
}
