package com.xxl.job.admin.framework.conf;

import org.apache.ibatis.mapping.DatabaseIdProvider;
import org.apache.ibatis.mapping.VendorDatabaseIdProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration(proxyBeanMethods = false)
public class DatabaseConfig {

    @Bean
    public DatabaseIdProvider databaseIdProvider() {
        Properties products = new Properties();
        products.setProperty("PostgreSQL", "pgsql");
        products.setProperty("MySQL", "mysql");
        products.setProperty("Microsoft SQL Server", "sqlserver");
        products.setProperty("Oracle", "oracle");

        VendorDatabaseIdProvider provider = new VendorDatabaseIdProvider();
        provider.setProperties(products);
        return provider;
    }
}
