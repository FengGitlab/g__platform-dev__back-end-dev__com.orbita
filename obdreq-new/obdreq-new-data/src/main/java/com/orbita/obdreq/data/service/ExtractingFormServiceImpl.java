package com.orbita.obdreq.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.obdreq.core.data.entity.ExtractingForm;
import com.orbita.obdreq.core.data.service.ExtractingFormService;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

@Service
@Component
public class ExtractingFormServiceImpl extends BaseMongoServiceImpl<ExtractingForm> implements ExtractingFormService {

    @Override
    public void deleteBySerialNumber(String serialNumber) {
        Query query = new Query(Criteria.where("serialNumber").is(serialNumber));
        getTemplate().remove(query, getEntityClass());
    }

    @Override
    public ExtractingForm findBySerialNumber(String serialNumber) {
        Query query = new Query(Criteria.where("serialNumber").is(serialNumber));
        return getTemplate().findOne(query, getEntityClass());
    }

}
