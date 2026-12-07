package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.business.model.XxlJobRegistry;
import com.xxl.job.admin.business.mapper.XxlJobRegistryMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Repository
@Profile("mongodb")
class MongoJobRegistryDao extends MongoJobCollection<XxlJobRegistry> implements XxlJobRegistryMapper {
    MongoJobRegistryDao(MongoTemplate mongo) {
        super(mongo, XxlJobRegistry.class);
    }

    @Override
    public List<Long> findDead(int timeout, Date nowTime) {
        Query filter = query(where("updateTime").lt(cutoff(timeout, nowTime)));
        filter.fields().include("_id");
        return find(filter).stream().map(XxlJobRegistry::getId).collect(Collectors.toList());
    }

    @Override
    public int removeDead(List<Long> ids) {
        return delete(query(where("_id").in(ids)));
    }

    @Override
    public List<XxlJobRegistry> findAll(int timeout, Date nowTime) {
        return find(query(where("updateTime").gt(cutoff(timeout, nowTime))));
    }

    private Date cutoff(int timeout, Date nowTime) {
        return new Date(nowTime.getTime() - timeout * 1000L);
    }

    @Override
    public int registrySaveOrUpdate(String group, String key, String value, Date updateTime) {
        Query filter = registration(group, key, value);
        Update change = new Update().set("updateTime", updateTime);
        int matched = update(filter, change);
        if (matched > 0) {
            return matched;
        }
        try {
            mongoTemplate.upsert(filter, change.setOnInsert("_id", nextId()), type);
            return 1;
        } catch (DuplicateKeyException concurrentInsert) {
            int updated = update(filter, new Update().set("updateTime", updateTime));
            if (updated == 0) {
                throw concurrentInsert;
            }
            return updated;
        }
    }

    @Override
    public int registryDelete(String group, String key, String value) {
        return delete(registration(group, key, value));
    }

    private Query registration(String group, String key, String value) {
        return query(where("registryGroup").is(group).and("registryKey").is(key).and("registryValue").is(value));
    }
    @Override
    public int removeByRegistryGroupAndKey(String group, String key) {
        return delete(query(where("registryGroup").is(group).and("registryKey").is(key)));
    }
}
