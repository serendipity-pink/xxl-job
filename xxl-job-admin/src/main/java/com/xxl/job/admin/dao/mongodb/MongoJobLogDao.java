package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.business.model.XxlJobLog;
import com.xxl.job.admin.business.model.XxlJobRegistry;
import com.xxl.job.admin.business.mapper.XxlJobLogMapper;
import org.bson.Document;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.BooleanOperators;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Repository
@Profile("mongodb")
class MongoJobLogDao extends MongoJobCollection<XxlJobLog> implements XxlJobLogMapper {
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "triggerTime", "_id");

    MongoJobLogDao(MongoTemplate mongo) {
        super(mongo, XxlJobLog.class);
    }

    @Override
    public List<XxlJobLog> pageList(int offset, int size, int jobGroup, int jobId, Date from, Date to, int status) {
        return page(pageFilter(jobGroup, jobId, from, to, status), Sort.by(Sort.Direction.DESC, "_id"), offset, size);
    }

    @Override
    public int pageListCount(int offset, int size, int jobGroup, int jobId, Date from, Date to, int status) {
        return count(pageFilter(jobGroup, jobId, from, to, status));
    }

    private Query pageFilter(int jobGroup, int jobId, Date from, Date to, int status) {
        Query filter = jobFilter(jobGroup, jobId);
        Criteria time = where("triggerTime");
        if (from != null) {
            time.gte(from);
        }
        if (to != null) {
            time.lte(to);
        }
        if (from != null || to != null) {
            filter.addCriteria(time);
        }
        switch (status) {
            case 1:
                filter.addCriteria(where("handleCode").is(200));
                break;
            case 2:
                filter.addCriteria(new Criteria().orOperator(where("triggerCode").nin(0, 200),
                        where("handleCode").nin(0, 200)));
                break;
            case 3:
                filter.addCriteria(awaitingCallback());
                break;
            default:
                break;
        }
        return filter;
    }

    private Query jobFilter(int jobGroup, int jobId) {
        Query filter = new Query();
        if (jobGroup > 0) {
            filter.addCriteria(where("jobGroup").is(jobGroup));
        }
        if (jobId > 0) {
            filter.addCriteria(where("jobId").is(jobId));
        }
        return filter;
    }

    @Override
    public XxlJobLog load(long id) {
        return mongoTemplate.findById(id, type);
    }

    @Override
    public long save(XxlJobLog log) {
        log.setId(nextId());
        return insert(log);
    }

    @Override
    public int updateTriggerInfo(XxlJobLog log) {
        return update(byId(log.getId()), new Update().set("triggerTime", log.getTriggerTime())
                .set("triggerCode", log.getTriggerCode()).set("triggerMsg", log.getTriggerMsg())
                .set("executorAddress", log.getExecutorAddress()).set("executorHandler", log.getExecutorHandler())
                .set("executorParam", log.getExecutorParam()).set("executorShardingParam", log.getExecutorShardingParam())
                .set("executorFailRetryCount", log.getExecutorFailRetryCount()));
    }

    @Override
    public int updateHandleInfo(XxlJobLog log) {
        Update change = new Update().set("handleTime", log.getHandleTime())
                .set("handleCode", log.getHandleCode()).set("handleMsg", log.getHandleMsg());
        if (log.getHandleCode() == 200) {
            change.set("alarmStatus", 1);
        }
        return update(byId(log.getId()), change);
    }

    @Override
    public int delete(int jobId) {
        return delete(query(where("jobId").is(jobId)));
    }

    @Override
    public Map<String, Object> findLogReport(Date from, Date to) {
        BooleanOperators.And isRunning = BooleanOperators.And
                .and(BooleanOperators.Or.or(ComparisonOperators.Eq.valueOf("triggerCode").equalToValue(0),
                        ComparisonOperators.Eq.valueOf("triggerCode").equalToValue(200)))
                .and(ComparisonOperators.Eq.valueOf("handleCode").equalToValue(0));
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(where("triggerTime").gte(from).lte(to)),
                Aggregation.group().count().as("triggerDayCount")
                        .sum(ConditionalOperators.when(isRunning).then(1).otherwise(0)).as("triggerDayCountRunning")
                        .sum(ConditionalOperators.when(where("handleCode").is(200)).then(1).otherwise(0))
                        .as("triggerDayCountSuc"));
        Document report = mongoTemplate.aggregate(aggregation, mongoTemplate.getCollectionName(type), Document.class).getUniqueMappedResult();
        return report == null ? Collections.emptyMap() : report;
    }

    private Criteria awaitingCallback() {
        return where("triggerCode").is(200).and("handleCode").is(0);
    }

    private Criteria running() {
        return where("triggerCode").in(0, 200).and("handleCode").is(0);
    }

    @Override
    public List<Long> findClearLogIds(int jobGroup, int jobId, Date before, int keep, int size) {
        Query filter = jobFilter(jobGroup, jobId);
        Criteria timeLimit = before == null ? null : where("triggerTime").lte(before);
        if (keep > 0) {
            Query retained = jobFilter(jobGroup, jobId).with(NEWEST_FIRST).skip(keep - 1L);
            retained.fields().include("triggerTime");
            XxlJobLog boundary = findOne(retained);
            if (boundary == null) {
                return Collections.emptyList();
            }
            Date boundaryTime = boundary.getTriggerTime();
            Criteria sameTime = where("triggerTime").is(boundaryTime).and("_id").lt(boundary.getId());
            Criteria older = boundaryTime == null ? sameTime : new Criteria().orOperator(
                    where("triggerTime").lt(boundaryTime), where("triggerTime").is(null), sameTime);
            filter.addCriteria(timeLimit == null ? older : new Criteria().andOperator(timeLimit, older));
        } else if (timeLimit != null) {
            filter.addCriteria(timeLimit);
        }
        filter.fields().include("_id");
        return page(filter, Sort.by("_id"), 0, size).stream().map(XxlJobLog::getId).collect(Collectors.toList());
    }

    @Override
    public int clearLog(List<Long> ids) {
        return delete(query(where("_id").in(ids)));
    }

    @Override
    public List<Long> findFailJobLogIds(int size) {
        Query filter = query(where("alarmStatus").is(0)
                .norOperator(running(), where("handleCode").is(200)));
        filter.fields().include("_id");
        return page(filter, Sort.by("_id"), 0, size).stream().map(XxlJobLog::getId).collect(Collectors.toList());
    }

    @Override
    public int updateAlarmStatus(long id, int oldStatus, int newStatus) {
        return update(byId(id).addCriteria(where("alarmStatus").is(oldStatus)),
                new Update().set("alarmStatus", newStatus));
    }

    @Override
    public List<Long> findLostJobIds(Date lostTime) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(awaitingCallback()
                        .and("triggerTime").lte(lostTime)),
                Aggregation.lookup(mongoTemplate.getCollectionName(XxlJobRegistry.class), "executorAddress", "registryValue", "registrations"),
                Aggregation.match(where("registrations.0").exists(false)),
                Aggregation.project("_id"));
        return mongoTemplate.aggregate(aggregation, mongoTemplate.getCollectionName(type), XxlJobLog.class).getMappedResults()
                .stream().map(XxlJobLog::getId).collect(Collectors.toList());
    }
}
