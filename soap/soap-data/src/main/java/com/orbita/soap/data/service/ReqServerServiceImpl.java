package com.orbita.soap.data.service;

import com.alibaba.dubbo.config.annotation.Reference;
import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.obdreq.core.data.entity.ReqOrder;
import com.orbita.obdreq.core.data.entity.ReqProcstate;
import com.orbita.obdreq.core.data.service.ReqOrderService;
import com.orbita.obdreq.core.data.service.ReqProcstateService;
import com.orbita.obdreq.core.util.DateUtils;
import com.orbita.obdreq.core.util.EmptyUtils;
import com.orbita.obdreq.core.util.XmlUtils;
import com.orbita.soap.core.service.ReqServer;
import org.springframework.stereotype.Component;

import javax.jws.WebService;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;

@Service
@Component
@WebService
public class ReqServerServiceImpl implements ReqServer {

    @Reference
    private ReqProcstateService reqProcstateService;

    @Reference
    private ReqOrderService reqOrderService;

    @SuppressWarnings("unchecked")
    @Override
    public String UserReqFeedback(String REQPROCSTATE) {
        Map<String, Object> resultMap = XmlUtils.xml2Map(REQPROCSTATE);
        if (EmptyUtils.isEmpty(resultMap)) {
            return "XML解析失败";
        }

        try {
            Map<String, Object> fileBody = (Map<String, Object>) resultMap.get("FileBody");
            Map<String, Object> procstate = (Map<String, Object>) fileBody.get("REQPROCSTATE");

            String[] requiredkeys = {"basicState", "reqID"};
            @SuppressWarnings("unused")
            String[] nonRequiredkeys = {"comment", "imagingBeginTime", "imagingEndTime", "targetID", "receiveState"};
            Arrays.stream(requiredkeys).forEach(key -> {
                if (EmptyUtils.isEmpty((String) procstate.get(key))) {
                    throw new NullPointerException(key + "为空");
                }
            });

            String imagingBeginTimeStr = (String) procstate.get("imagingBeginTime");
            String imagingEndTimeStr = (String) procstate.get("imagingEndTime");
            String targetID = (String) procstate.get("targetID");
            String receiveState = (String) procstate.get("receiveState");
            String basicState = (String) procstate.get("basicState");
            String reqID = (String) procstate.get("reqID");
            String comment = (String) procstate.get("comment");
            Date imagingBeginTime = null;
            Date imagingEndTime = null;

            try {
                imagingBeginTime = DateUtils.parseDate(imagingBeginTimeStr, DateUtils.ISO_SHORT_DATE_TIME_FORMAT);
            } catch (Exception e) {
                if (EmptyUtils.isNotEmpty(imagingBeginTimeStr)) {
                    imagingBeginTime = DateUtils.parseDate(imagingBeginTimeStr, DateUtils.ISO_DATE_TIME_FORMAT);
                }
            }
            try {
                imagingEndTime = DateUtils.parseDate(imagingEndTimeStr, DateUtils.ISO_SHORT_DATE_TIME_FORMAT);
            } catch (Exception e) {
                if (EmptyUtils.isNotEmpty(imagingEndTimeStr)) {
                    imagingEndTime = DateUtils.parseDate(imagingEndTimeStr, DateUtils.ISO_DATE_TIME_FORMAT);
                }
            }

            ReqOrder req = reqOrderService.findEnabledByReqOrderId(reqID);
            if (req == null) {
                throw new NullPointerException("reqID无效");
            }

            ReqProcstate entity = new ReqProcstate();
            entity.setComment(comment);
            entity.setImagingBeginTime(imagingBeginTime);
            entity.setImagingEndTime(imagingEndTime);
            entity.setReqID(reqID);
            entity.setTargetID(targetID);
            if (EmptyUtils.isNotEmpty(receiveState)) {
                entity.setReceiveState(ReqProcstate.ReceiveStateEnum.valueOf(receiveState));
                req.setReceiveState(ReqProcstate.ReceiveStateEnum.valueOf(receiveState));
            }
            entity.setBasicState(ReqProcstate.BasicStateEnum.valueOf(basicState));
            req.setBasicState(ReqProcstate.BasicStateEnum.valueOf(basicState));

            reqProcstateService.save(entity);
            reqOrderService.save(req);

            return "SUCCESS";
        } catch (NullPointerException e) {
            e.printStackTrace();
            return e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            return "XML解析失败";
        }
    }
}
