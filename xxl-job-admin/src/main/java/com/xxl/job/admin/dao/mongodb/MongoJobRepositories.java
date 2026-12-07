package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.business.model.XxlJobInfo;
import com.xxl.job.admin.business.model.XxlJobLogGlue;
import com.xxl.job.admin.business.model.XxlJobLogReport;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.util.Date;
import java.util.List;

@Configuration(proxyBeanMethods = false)
@Profile("mongodb")
@EnableMongoRepositories(basePackageClasses = MongoJobRepositories.class, considerNestedRepositories = true)
class MongoJobRepositories {
    interface Info extends MongoRepository<XxlJobInfo, Integer> {
        List<XxlJobInfo> findByJobGroup(int jobGroup);
    }

    interface LogGlue extends MongoRepository<XxlJobLogGlue, Integer> {
        List<XxlJobLogGlue> findByJobIdOrderByIdDesc(int jobId);
    }

    interface LogReport extends MongoRepository<XxlJobLogReport, Integer> {
        @Query(value = "{ 'triggerDay': { '$gte': ?0, '$lte': ?1 } }", sort = "{ 'triggerDay': 1 }")
        List<XxlJobLogReport> findDuring(Date from, Date to);
    }
}
