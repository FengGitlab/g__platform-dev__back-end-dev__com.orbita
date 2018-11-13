package com.orbita.satellite.data.service;

import com.orbita.satellite.core.base.entity.BaseMongoEntity;
import com.orbita.satellite.core.base.service.BaseMongoService;
import com.orbita.satellite.core.util.EmptyUtils;
import com.orbita.satellite.core.view.PageModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.ParameterizedType;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class BaseMongoServiceImpl<T extends BaseMongoEntity> implements BaseMongoService<T> {

    @Autowired
    private MongoTemplate mongoTemplate;

    public MongoTemplate getTemplate() {
        return mongoTemplate;
    }

    @SuppressWarnings("unchecked")
    public Class<T> getEntityClass() {
        return (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    @Override
    public T findOne(String id) {
        return getTemplate().findById(id, getEntityClass());
    }

    @Override
    public List<T> find() {
        return getTemplate().findAll(getEntityClass());
    }

    @Override
    public List<T> find(Collection<String> ids) {
        return getTemplate().find(new Query(Criteria.where("_id").in(ids)), getEntityClass());
    }

    @Override
    public List<T> findBy(String field, Object value) {
        return getTemplate().find(new Query(Criteria.where(field).is(value)), getEntityClass());
    }

    @Override
    public List<T> findBy(HashMap<String, Object> map) {
        Query query = new Query();
        map.forEach((k, v) -> query.addCriteria(Criteria.where(k).is(v)));
        return getTemplate().find(query, getEntityClass());
    }

    @Override
    public void save(T entity) {
        entity.setUpdateTime(new Date());
        getTemplate().save(entity);
    }

    @Override
    public void save(Collection<T> entities) {
        entities.forEach(this::save);
    }

    @Override
    public void delete(T entity) {
        getTemplate().remove(entity);
    }

    @Override
    public void delete(Collection<String> ids) {
        getTemplate().remove(new Query(Criteria.where("_id").in(ids)), getEntityClass());
    }

    @Override
    public PageModel<T> findPage(Integer pageNumber, Integer pageSize, Sort sort) {
        return findPageByRegex(pageNumber, pageSize, null, null, sort);
    }

    @Override
    public PageModel<T> findPageByRegex(Integer pageNumber, Integer pageSize, String searchField, String searchValue, Sort sort) {
        Query query = new Query();

        if (EmptyUtils.isNotEmpty(searchField) && EmptyUtils.isNotEmpty(searchValue)) {
            query.addCriteria(Criteria.where(searchField).regex(searchValue));
        }
        int total = Math.toIntExact(getTemplate().count(query, getEntityClass()));

        query.with(sort).skip(pageNumber * pageSize).limit(pageSize);
        List<T> elements = getTemplate().find(query, getEntityClass());
        PageModel<T> pageModel = new PageModel<>();
        pageModel.setElements(elements);
        pageModel.setPageNumber(pageNumber);
        pageModel.setPageSize(pageSize);
        pageModel.setTotalElements(total);
        pageModel.setTotalPages((int) Math.ceil(total * 1.0 / pageSize));

        return pageModel;
    }
}
