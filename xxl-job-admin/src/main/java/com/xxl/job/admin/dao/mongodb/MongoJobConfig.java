package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.business.mapper.XxlJobLockMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.query.Update;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Configuration(proxyBeanMethods = false)
@Profile("mongodb")
class MongoJobConfig {
    @Bean
    SimpleMongoClientDatabaseFactory mongoDatabaseFactory(@Value("${xxl.job.mongodb.uri}") String uri) {
        return new SimpleMongoClientDatabaseFactory(uri);
    }

    @Bean
    MongoTemplate mongoTemplate(SimpleMongoClientDatabaseFactory factory) {
        return new MongoTemplate(factory);
    }

    @Bean
    MongoTransactionManager transactionManager(SimpleMongoClientDatabaseFactory factory) {
        return new MongoTransactionManager(factory);
    }

    @Bean
    XxlJobLockMapper xxlJobLockMapper(MongoTemplate mongo) {
        return () -> {
            // A write to the same document serializes scheduler transactions.
            var result = mongo.updateFirst(query(where("_id").is("schedule_lock")),
                    new Update().inc("version", 1L), "xxl_job_lock");
            if (result.getMatchedCount() != 1) {
                throw new IllegalStateException("MongoDB schedule_lock document is missing");
            }
            return "schedule_lock";
        };
    }
}
