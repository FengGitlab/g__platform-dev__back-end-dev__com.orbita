package com.orbita.obdreq.data.dao;

import com.orbita.obdreq.core.base.dao.BaseMysqlDao;
import com.orbita.obdreq.core.data.entity.City;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityDao extends BaseMysqlDao<City> {

    @Query("from City where code=?1")
    City findByCode(String code);

    @Query("from City where parent_id=?1")
    List<City> findByParentId(Long id);

    @Query("from City where name like %?1% ")
    List<City> findByKeyword(String keyword);

    @Query("from City where parent_id=:id")
    List<City> findByparent(@Param("id") Long id);

}