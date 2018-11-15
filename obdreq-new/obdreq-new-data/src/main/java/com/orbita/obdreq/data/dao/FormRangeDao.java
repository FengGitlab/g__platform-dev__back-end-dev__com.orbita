package com.orbita.obdreq.data.dao;


import com.orbita.obdreq.core.base.dao.BaseMongoDao;
import com.orbita.obdreq.core.data.entity.FormRange;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormRangeDao extends BaseMongoDao<FormRange> {

    @Query("{'rangeType': {$eq: ?0}, 'disabled': false}")
    List<FormRange> findEnabledByType(FormRange.RangeTypeEnum type);

    @Query("{'rangeType': {$eq: ?0}, 'value': {$eq: ?1}, 'disabled': false}")
    FormRange findEnabledByTypeAndValue(FormRange.RangeTypeEnum rangeType, String value);

}