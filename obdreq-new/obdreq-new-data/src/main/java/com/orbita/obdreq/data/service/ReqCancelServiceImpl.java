package com.orbita.obdreq.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.obdreq.core.data.entity.ReqCancel;
import com.orbita.obdreq.core.data.service.ReqCancelService;
import org.springframework.stereotype.Component;

@Service
@Component
public class ReqCancelServiceImpl
        extends BaseMongoServiceImpl<ReqCancel>
        implements ReqCancelService {

}
