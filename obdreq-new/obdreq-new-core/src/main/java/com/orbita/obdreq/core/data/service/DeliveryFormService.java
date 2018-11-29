package com.orbita.obdreq.core.data.service;

import com.orbita.obdreq.core.base.service.BaseMongoService;
import com.orbita.obdreq.core.data.entity.DeliveryForm;

public interface DeliveryFormService extends BaseMongoService<DeliveryForm> {
    void deleteByProjectNumber(String projectNumber);

    DeliveryForm findByProjectNumber(String projectNumber);
}
