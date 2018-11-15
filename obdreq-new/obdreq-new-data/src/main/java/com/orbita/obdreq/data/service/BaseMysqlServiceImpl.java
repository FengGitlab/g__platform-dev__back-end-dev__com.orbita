package com.orbita.obdreq.data.service;

import com.orbita.obdreq.core.base.dao.BaseMysqlDao;
import com.orbita.obdreq.core.base.entity.BaseMysqlEntity;
import com.orbita.obdreq.core.base.service.BaseMysqlService;

import java.lang.reflect.ParameterizedType;
import java.util.List;

public abstract class BaseMysqlServiceImpl<T extends BaseMysqlEntity> implements BaseMysqlService<T> {

    public abstract BaseMysqlDao getDao();

    @Override
    public List<T> findAll() {
        return getDao().findAll();
    }

    @Override
    public T findOne(Long id) {
        return (T) getDao().findById(id).get();
    }

    @Override
    public List<T> find(List<Long> ids) {
        return getDao().findAllById(ids);
    }

    @Override
    public void save(T entity) {
        getDao().save(entity);
    }

    @Override
    public void delete(T entity) {
        getDao().delete(entity);
    }

    @Override
    public void delete(List<Long> ids) {
        ids.forEach(getDao()::deleteById);
    }

}
