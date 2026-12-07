package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.business.model.XxlJobGroup;
import com.xxl.job.admin.business.mapper.XxlJobGroupMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Repository
@Profile("mongodb")
class MongoJobGroupDao extends MongoJobCollection<XxlJobGroup> implements XxlJobGroupMapper {
    private static final Sort ORDER = Sort.by("appname", "name", "_id");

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
        return update(byId(group.getId()), new Update()
                .set("name", group.getName()).set("addressType", group.getAddressType())
                .set("addressList", group.getAddressList()).set("accessToken", group.getAccessToken())
                .set("updateTime", group.getUpdateTime()));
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
    public List<XxlJobGroup> pageList(int offset, int pagesize, String appname, String name) {
        return page(pageFilter(appname, name), ORDER, offset, pagesize);
    }

    @Override
    public int pageListCount(int offset, int pagesize, String appname, String name) {
        return count(pageFilter(appname, name));
    }

    @Override
    public XxlJobGroup loadByAppname(String appname) {
        return findOne(Query.query(where("appname").is(appname)).collation(NAME_COLLATION));
    }

    private Query pageFilter(String appname, String name) {
        Query filter = new Query();
        contains(filter, "appname", appname);
        contains(filter, "name", name);
        return filter;
    }
}
