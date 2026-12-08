package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.core.model.XxlJobGroup;
import com.xxl.job.admin.dao.XxlJobGroupDao;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Repository
@Profile("mongodb")
class MongoJobGroupDao extends MongoJobCollection<XxlJobGroup> implements XxlJobGroupDao {
    private static final Sort ORDER = Sort.by("appname", "title", "_id");

    MongoJobGroupDao(MongoTemplate mongo) {
        super(mongo, XxlJobGroup.class);
    }

    @Override
    public List<XxlJobGroup> findAll() {
        return find(new Query().with(ORDER));
    }

    @Override
    public List<XxlJobGroup> findByAddressType(int addressType) {
        return find(Query.query(where("addressType").is(addressType)).with(ORDER));
    }

    @Override
    public int save(XxlJobGroup group) {
        group.setId(Math.toIntExact(nextId()));
        return insert(group);
    }

    @Override
    public int update(XxlJobGroup group) {
        return replace(group.getId(), group);
    }

    @Override
    public int remove(int id) {
        return delete(byId(id));
    }

    @Override
    public XxlJobGroup load(int id) {
        return mongoTemplate.findById(id, type);
    }

    @Override
    public List<XxlJobGroup> pageList(int offset, int pagesize, String appname, String title) {
        return page(pageFilter(appname, title), ORDER, offset, pagesize);
    }

    @Override
    public int pageListCount(int offset, int pagesize, String appname, String title) {
        return count(pageFilter(appname, title));
    }

    private Query pageFilter(String appname, String title) {
        Query filter = new Query();
        contains(filter, "appname", appname);
        contains(filter, "title", title);
        return filter;
    }
}
