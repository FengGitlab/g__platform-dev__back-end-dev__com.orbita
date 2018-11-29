package com.orbita.obdreq.core.data.service;

import com.orbita.obdreq.core.base.service.BaseMongoService;
import com.orbita.obdreq.core.data.entity.ExtractingForm;

public interface ExtractingFormService extends BaseMongoService<ExtractingForm> {
    void deleteBySerialNumber(String serialNumber);

    ExtractingForm findBySerialNumber(String serialNumber);
}
