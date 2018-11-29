package com.orbita.obdreq.core.data.service;

import com.orbita.obdreq.core.base.service.BaseMongoService;
import com.orbita.obdreq.core.data.entity.DeliveryApproval;
import com.orbita.obdreq.core.view.PageModel;

import java.util.Date;

public interface DeliveryApprovalService extends BaseMongoService<DeliveryApproval> {
    PageModel<DeliveryApproval> findEnabledPageByTimeAndRegex(String regex, Date start, Date end, Integer pageNumber, Integer pageSize);
}
