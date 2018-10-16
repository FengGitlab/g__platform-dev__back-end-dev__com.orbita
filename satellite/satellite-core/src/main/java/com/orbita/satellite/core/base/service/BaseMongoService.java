package com.orbita.satellite.core.base.service;

import com.orbita.satellite.core.base.entity.BaseMongoEntity;
import com.orbita.satellite.core.view.PageModel;
import org.springframework.data.domain.Sort;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface BaseMongoService<T extends BaseMongoEntity> {

    T findOne(String id);

    List<T> find();

    List<T> find(Collection<String> ids);

    List<T> findBy(String field, Object value);

    List<T> findBy(HashMap<String, Object> map);

    void save(T entity);

    void save(Collection<T> entities);

    void delete(T entity);

    void delete(Collection<String> ids);

    PageModel<T> findPage(Integer pageNumber, Integer pageSize, Sort sort);

    PageModel<T> findPageByRegex(Integer pageNumber, Integer pageSize, String searchField, String searchValue, Sort sort);

}
