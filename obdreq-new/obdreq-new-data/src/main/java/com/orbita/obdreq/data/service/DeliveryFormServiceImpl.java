package com.orbita.obdreq.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.obdreq.core.data.entity.DeliveryForm;
import com.orbita.obdreq.core.data.service.DeliveryFormService;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import javax.swing.*;

@Service
@Component
public class DeliveryFormServiceImpl extends BaseMongoServiceImpl<DeliveryForm> implements DeliveryFormService {

    @Override
    public void deleteByProjectNumber(String projectNumber) {
        Query query = new Query(Criteria.where("projectNumber").is(projectNumber));
        getTemplate().remove(query, getEntityClass());
    }

    @Override
    public DeliveryForm findByProjectNumber(String projectNumber) {
        Query query = new Query(Criteria.where("projectNumber").is(projectNumber));
        return getTemplate().findOne(query, getEntityClass());
    }

}
