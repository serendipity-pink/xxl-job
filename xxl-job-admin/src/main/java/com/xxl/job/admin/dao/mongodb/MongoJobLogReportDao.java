package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.business.model.XxlJobLogReport;
import com.xxl.job.admin.business.mapper.XxlJobLogReportMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Repository
@Profile("mongodb")
class MongoJobLogReportDao extends MongoJobCollection<XxlJobLogReport> implements XxlJobLogReportMapper {
    private final MongoJobRepositories.LogReport repository;

    MongoJobLogReportDao(MongoTemplate mongo, MongoJobRepositories.LogReport repository) {
        super(mongo, XxlJobLogReport.class);
        this.repository = repository;
    }

    @Override
    public int saveOrUpdate(XxlJobLogReport report) {
        var filter = query(where("triggerDay").is(report.getTriggerDay()));
        Update change = counts(report).set("updateTime", report.getUpdateTime());
        if (update(filter, change) == 0) {
            int id = Math.toIntExact(nextId());
            try {
                mongoTemplate.upsert(filter, counts(report).set("updateTime", report.getUpdateTime())
                        .setOnInsert("_id", id), type);
            } catch (DuplicateKeyException concurrentInsert) {
                if (update(filter, change) == 0) {
                    throw concurrentInsert;
                }
            }
        }
        return 1;
    }

    private Update counts(XxlJobLogReport report) {
        return new Update().set("runningCount", report.getRunningCount()).set("sucCount", report.getSucCount())
                .set("failCount", report.getFailCount());
    }

    @Override
    public List<XxlJobLogReport> queryLogReport(Date from, Date to) {
        return repository.findDuring(from, to);
    }

    @Override
    public XxlJobLogReport queryLogReportTotal() {
        Aggregation aggregation = Aggregation.newAggregation(Aggregation.group()
                .sum("runningCount").as("runningCount").sum("sucCount").as("sucCount")
                .sum("failCount").as("failCount"), Aggregation.project("runningCount", "sucCount", "failCount").andExclude("_id"));
        XxlJobLogReport total = mongoTemplate.aggregate(aggregation, mongoTemplate.getCollectionName(type), type).getUniqueMappedResult();
        return total == null ? new XxlJobLogReport() : total;
    }
}
