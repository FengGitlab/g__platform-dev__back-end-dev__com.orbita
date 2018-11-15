package com.orbita.obdreq.core.data.service;

import com.orbita.obdreq.core.base.service.BaseMysqlService;
import com.orbita.obdreq.core.data.entity.City;

import java.util.List;

public interface CityService extends BaseMysqlService<City> {

    City findByCode(String code);

    List<City> findByParentId(Long id);

    List<City> findByKeyword(String keyword);

    List<City> findByKeywordAndId(String keyword, Long id);

    List<City> findByKeywordAndId(String keyword);

}
