package com.orbita.obdreq.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.obdreq.core.data.entity.FormRange;
import com.orbita.obdreq.core.data.service.FormRangeService;
import com.orbita.obdreq.data.dao.FormRangeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Service
@Component
public class FormRangeServiceImpl
        extends BaseMongoServiceImpl<FormRange>
        implements FormRangeService {

    @Autowired
    private FormRangeDao formRangeDao;

    public FormRangeDao getDao() {
        return formRangeDao;
    }

    @Override
    public List<FormRange> findEnabledByType(FormRange.RangeTypeEnum type) {
        return getDao().findEnabledByType(type);
    }

    @Override
    public FormRange findEnabledByTypeAndValue(FormRange.RangeTypeEnum rangeType, String value) {
        return getDao().findEnabledByTypeAndValue(rangeType, value);
    }

}
