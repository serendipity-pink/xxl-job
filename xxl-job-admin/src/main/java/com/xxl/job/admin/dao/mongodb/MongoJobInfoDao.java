package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.core.model.XxlJobInfo;
import com.xxl.job.admin.dao.XxlJobInfoDao;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Repository
@Profile("mongodb")
class MongoJobInfoDao extends MongoJobCollection<XxlJobInfo> implements XxlJobInfoDao {
    private final MongoJobRepositories.Info repository;

    MongoJobInfoDao(MongoTemplate mongo, MongoJobRepositories.Info repository) {
        super(mongo, XxlJobInfo.class);
        this.repository = repository;
    }

    @Override
    public List<XxlJobInfo> pageList(int offset, int pagesize, int jobGroup, int triggerStatus,
                                    String jobDesc, String executorHandler, String author) {
        return page(pageFilter(jobGroup, triggerStatus, jobDesc, executorHandler, author),
                Sort.by(Sort.Direction.DESC, "_id"), offset, pagesize);
    }

    @Override
    public int pageListCount(int offset, int pagesize, int jobGroup, int triggerStatus,
                             String jobDesc, String executorHandler, String author) {
        return count(pageFilter(jobGroup, triggerStatus, jobDesc, executorHandler, author));
    }

    private Query pageFilter(int jobGroup, int triggerStatus, String jobDesc, String executorHandler, String author) {
        Query filter = new Query();
        if (jobGroup > 0) {
            filter.addCriteria(where("jobGroup").is(jobGroup));
        }
        if (triggerStatus >= 0) {
            filter.addCriteria(where("triggerStatus").is(triggerStatus));
        }
        contains(filter, "jobDesc", jobDesc);
        contains(filter, "executorHandler", executorHandler);
        contains(filter, "author", author);
        return filter;
    }

    @Override
    public int save(XxlJobInfo job) {
        job.setId(Math.toIntExact(nextId()));
        return insert(job);
    }

    @Override
    public XxlJobInfo loadById(int id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public int update(XxlJobInfo job) {
        return update(byId(job.getId()), new Update()
                .set("jobGroup", job.getJobGroup())
                .set("jobDesc", job.getJobDesc())
                .set("updateTime", job.getUpdateTime())
                .set("author", job.getAuthor())
                .set("alarmEmail", job.getAlarmEmail())
                .set("scheduleType", job.getScheduleType())
                .set("scheduleConf", job.getScheduleConf())
                .set("misfireStrategy", job.getMisfireStrategy())
                .set("executorRouteStrategy", job.getExecutorRouteStrategy())
                .set("executorHandler", job.getExecutorHandler())
                .set("executorParam", job.getExecutorParam())
                .set("executorBlockStrategy", job.getExecutorBlockStrategy())
                .set("executorTimeout", job.getExecutorTimeout())
                .set("executorFailRetryCount", job.getExecutorFailRetryCount())
                .set("glueType", job.getGlueType())
                .set("glueSource", job.getGlueSource())
                .set("glueRemark", job.getGlueRemark())
                .set("glueUpdatetime", job.getGlueUpdatetime())
                .set("childJobId", job.getChildJobId())
                .set("triggerStatus", job.getTriggerStatus())
                .set("triggerLastTime", job.getTriggerLastTime())
                .set("triggerNextTime", job.getTriggerNextTime()));
    }

    @Override
    public int delete(long id) {
        return delete(byId(id));
    }

    @Override
    public List<XxlJobInfo> getJobsByGroup(int jobGroup) {
        return repository.findByJobGroup(jobGroup);
    }

    @Override
    public int findAllCount() {
        return Math.toIntExact(repository.count());
    }

    @Override
    public List<XxlJobInfo> scheduleJobQuery(long maxNextTime, int pagesize) {
        return page(query(where("triggerStatus").is(1).and("triggerNextTime").lte(maxNextTime)),
                Sort.by("_id"), 0, pagesize);
    }

    @Override
    public int scheduleUpdate(XxlJobInfo job) {
        return update(activeJob(job.getId()), scheduleFields(job));
    }

    @Override
    public boolean claimSchedule(XxlJobInfo job, long expectedNextTime) {
        Query filter = activeJob(job.getId()).addCriteria(where("triggerNextTime").is(expectedNextTime));
        return update(filter, scheduleFields(job)) > 0;
    }

    private Query activeJob(int id) {
        return byId(id).addCriteria(where("triggerStatus").is(1));
    }

    private Update scheduleFields(XxlJobInfo job) {
        Update change = new Update().set("triggerLastTime", job.getTriggerLastTime())
                .set("triggerNextTime", job.getTriggerNextTime())
                .set("triggerStatus", job.getTriggerStatus());
        return change;
    }
}
