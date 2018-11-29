package com.orbita.obdreq.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.obdreq.core.data.entity.DeliveryApproval;
import com.orbita.obdreq.core.data.service.DeliveryApprovalService;
import com.orbita.obdreq.core.view.PageModel;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Service
@Component
public class DeliveryApprovalServiceImpl extends BaseMongoServiceImpl<DeliveryApproval> implements DeliveryApprovalService {

    @Override
    public PageModel<DeliveryApproval> findEnabledPageByTimeAndRegex(String regex, Date start, Date end, Integer pageNumber, Integer pageSize) {
        Query query = new Query();
        query.addCriteria(Criteria.where("disabled").is(Boolean.FALSE));
        if (start != null && end != null && start.before(end)) {
            query.addCriteria(Criteria.where("applicationTime").gte(start).lte(end));
        }
        query.addCriteria(Criteria.where("").orOperator(
                Criteria.where("number").regex(regex),
                Criteria.where("ApprovalTypeEnum").regex(regex),
                Criteria.where("applicant").regex(regex),
                Criteria.where("applicationTime").regex(regex),
                Criteria.where("approvalState").regex(regex)
        ));
        query.skip(pageNumber * pageSize);
        query.limit(pageSize);
        query.with(Sort.by(Sort.Direction.DESC, "applicationTime"));
        int count = Math.toIntExact(getTemplate().count(query, getEntityClass()));
        List<DeliveryApproval> content = getTemplate().find(query, getEntityClass());
        return new PageModel<>(pageSize, pageNumber, count, content);
    }

}
