package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.business.model.XxlJobLogGlue;
import com.xxl.job.admin.business.mapper.XxlJobLogGlueMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Repository
@Profile("mongodb")
class MongoJobLogGlueDao extends MongoJobCollection<XxlJobLogGlue> implements XxlJobLogGlueMapper {
    private final MongoJobRepositories.LogGlue repository;

    MongoJobLogGlueDao(MongoTemplate mongo, MongoJobRepositories.LogGlue repository) {
        super(mongo, XxlJobLogGlue.class);
        this.repository = repository;
    }

    @Override
    public int save(XxlJobLogGlue glue) {
        glue.setId(Math.toIntExact(nextId()));
        return insert(glue);
    }

    @Override
    public List<XxlJobLogGlue> findByJobId(int jobId) {
        return repository.findByJobIdOrderByIdDesc(jobId);
    }

    @Override
    public int removeOld(int jobId, int limit) {
        if (limit <= 0) {
            return deleteByJobId(jobId);
        }
        Query recent = query(where("jobId").is(jobId))
                .with(Sort.by(Sort.Direction.DESC, "updateTime", "_id")).skip(limit - 1L);
        recent.fields().include("updateTime");
        XxlJobLogGlue boundary = findOne(recent);
        if (boundary == null) {
            return 0;
        }
        Date updateTime = boundary.getUpdateTime();
        Criteria sameTime = where("updateTime").is(updateTime).and("_id").lt(boundary.getId());
        Criteria older = updateTime == null ? sameTime : new Criteria().orOperator(
                where("updateTime").lt(updateTime), where("updateTime").is(null), sameTime);
        return delete(query(where("jobId").is(jobId)).addCriteria(older));
    }

    @Override
    public int deleteByJobId(int jobId) {
        return delete(query(where("jobId").is(jobId)));
    }
}
