package com.orbita.obdreq.core.base.service;

import com.orbita.obdreq.core.base.entity.BaseMysqlEntity;
import com.orbita.obdreq.core.view.PageModel;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;

public interface BaseMysqlService<T extends BaseMysqlEntity> {

    List<T> findAll();

    T findOne(Long id);

    List<T> find(List<Long> ids);

    void save(T entity);

    void delete(T entity);

    void delete(List<Long> ids);

}
