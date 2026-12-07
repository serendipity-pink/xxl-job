package com.xxl.job.admin.dao.mongodb;

import com.xxl.job.admin.framework.model.XxlJobUser;
import com.xxl.job.admin.framework.mapper.XxlJobUserMapper;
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
class MongoJobUserDao extends MongoJobCollection<XxlJobUser> implements XxlJobUserMapper {
    MongoJobUserDao(MongoTemplate mongo) {
        super(mongo, XxlJobUser.class);
    }

    @Override
    public List<XxlJobUser> pageList(int offset, int pagesize, String username, int role) {
        return page(pageFilter(username, role), Sort.by("username"), offset, pagesize);
    }

    @Override
    public int pageListCount(int offset, int pagesize, String username, int role) {
        return count(pageFilter(username, role));
    }

    private Query pageFilter(String username, int role) {
        Query filter = new Query();
        contains(filter, "username", username);
        if (role >= 0) {
            filter.addCriteria(where("role").is(role));
        }
        return filter;
    }

    @Override
    public XxlJobUser loadByUserName(String username) {
        return findOne(Query.query(where("username").is(username)).collation(NAME_COLLATION));
    }

    @Override
    public int save(XxlJobUser user) {
        user.setId(Math.toIntExact(nextId()));
        return insert(user);
    }

    @Override
    public int update(XxlJobUser user) {
        Update change = new Update().set("role", user.getRole()).set("permission", user.getPermission());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            change.set("password", user.getPassword());
        }
        return update(byId(user.getId()), change);
    }

    @Override
    public int delete(int id) {
        return delete(byId(id));
    }
    @Override
    public XxlJobUser loadById(int id) {
        return mongoTemplate.findById(id, type);
    }

    @Override
    public int updateToken(int id, String token) {
        return update(byId(id), new Update().set("token", token));
    }
}
