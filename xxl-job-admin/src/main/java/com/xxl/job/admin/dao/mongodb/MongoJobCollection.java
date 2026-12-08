package com.xxl.job.admin.dao.mongodb;

import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

abstract class MongoJobCollection<T> {
    final MongoTemplate mongoTemplate;
    final Class<T> type;

    MongoJobCollection(MongoTemplate mongoTemplate, Class<T> type) {
        this.mongoTemplate = mongoTemplate;
        this.type = type;
    }

    long nextId() {
        Document result = mongoTemplate.findAndModify(query(where("_id").is(mongoTemplate.getCollectionName(type))),
                new Update().inc("value", 1L), FindAndModifyOptions.options().upsert(true).returnNew(true),
                Document.class, "xxl_job_sequence");
        return ((Number) result.get("value")).longValue();
    }

    static Query byId(Number id) {
        return query(where("_id").is(id));
    }

    static void contains(Query filter, String field, String value) {
        if (value != null && !value.isEmpty()) {
            filter.addCriteria(where(field).regex(Pattern.compile(Pattern.quote(value))));
        }
    }

    List<T> find(Query filter) {
        return mongoTemplate.find(filter, type);
    }

    List<T> page(Query filter, Sort sort, int offset, int size) {
        if (size <= 0) {
            return Collections.emptyList();
        }
        return find(filter.with(sort).skip(offset).limit(size));
    }

    T findOne(Query filter) {
        return mongoTemplate.findOne(filter, type);
    }

    int count(Query filter) {
        return Math.toIntExact(mongoTemplate.count(filter, type));
    }

    int insert(T value) {
        mongoTemplate.insert(value);
        return 1;
    }

    int update(Query filter, Update update) {
        return (int) mongoTemplate.updateFirst(filter, update, type).getMatchedCount();
    }

    int delete(Query filter) {
        return Math.toIntExact(mongoTemplate.remove(filter, type).getDeletedCount());
    }

    int replace(Number id, T value) {
        Document document = new Document();
        mongoTemplate.getConverter().write(value, document);
        return (int) mongoTemplate.getCollection(mongoTemplate.getCollectionName(type)).replaceOne(new Document("_id", id), document).getMatchedCount();
    }
}
