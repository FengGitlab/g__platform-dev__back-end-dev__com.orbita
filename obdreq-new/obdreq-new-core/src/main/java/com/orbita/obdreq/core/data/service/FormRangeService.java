package com.orbita.obdreq.core.data.service;

import com.orbita.obdreq.core.base.service.BaseMongoService;
import com.orbita.obdreq.core.data.entity.FormRange;

import java.util.List;

public interface FormRangeService extends BaseMongoService<FormRange> {

    List<FormRange> findEnabledByType(FormRange.RangeTypeEnum type);

    FormRange findEnabledByTypeAndValue(FormRange.RangeTypeEnum rangeType, String value);

}
