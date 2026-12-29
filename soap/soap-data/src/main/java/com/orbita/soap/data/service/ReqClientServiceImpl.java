package com.orbita.soap.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.soap.core.service.ReqClient;
import org.springframework.stereotype.Component;
import org.tempuri.GenericService;
import org.tempuri.IGenericService;

import javax.xml.ws.WebServiceException;

@Service
@Component
public class ReqClientServiceImpl implements ReqClient {

    private IGenericService iGenericService;

    {
        try {
            iGenericService = new GenericService().getBasicHttpBindingIGenericService();
        } catch (WebServiceException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String reqlist(String requirement) {
        return iGenericService.reqlist(requirement);
    }

    @Override
    public String reqCancel(String requirement) {
        return iGenericService.reqCancel(requirement);
    }

}
