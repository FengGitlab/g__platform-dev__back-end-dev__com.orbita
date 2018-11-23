package com.orbita.obdreq.core.base.service;

import com.orbita.obdreq.core.base.entity.BaseMongoEntity;
import com.orbita.obdreq.core.util.GroupPropertyFilter;
import com.orbita.obdreq.core.view.PageModel;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.Collection;
import java.util.List;

public interface BaseMongoService<T extends BaseMongoEntity> {

    T findOne(String id);

    List<T> find();

    List<T> find(Collection<String> ids);

    void save(T entity);

    void save(Collection<T> entities);

    void delete(T entity);

    void delete(Collection<String> ids);

    PageModel<T> findPage(Integer pageNumber, Integer pageSize, Sort sort);

    PageModel<T> findPageByRegex(Integer pageNumber, Integer pageSize, String searchField, String searchValue, Sort sort);


    List<T> findByGroup(GroupPropertyFilter groupPropertyFilter, String order);


    PageModel<T> findPage(int pageNo, int pageSize, GroupPropertyFilter andFilter, GroupPropertyFilter orFilter, Sort sort);

    Integer getCount(GroupPropertyFilter andFilter, GroupPropertyFilter orFilter);

    PageModel<T> findPage(int pageNo, int pageSize, GroupPropertyFilter groupPropertyFilter, String order);

    Criteria buildCriteriaByGroupProperty(GroupPropertyFilter groupPropertyFilter);

}
