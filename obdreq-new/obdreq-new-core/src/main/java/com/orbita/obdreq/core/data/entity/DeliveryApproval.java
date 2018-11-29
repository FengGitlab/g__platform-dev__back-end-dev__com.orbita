package com.orbita.obdreq.core.data.entity;

import com.orbita.obdreq.core.annotation.MetaData;
import com.orbita.obdreq.core.base.entity.BaseMongoEntity;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@MetaData("出库申请")
@Document(collection = "req_delivery_approval")
@CompoundIndexes({@CompoundIndex(name = "index_number", def = "{'number':1}")})
public class DeliveryApproval extends BaseMongoEntity {

    @MetaData("编号")
    private String number;

    @MetaData("申请类型")
    private ApprovalTypeEnum approvalType;

    @MetaData("申请人")
    private String applicant;

    @MetaData("申请时间")
    private Date applicationTime;

    @MetaData("状态")
    private ApprovalStateEnum approvalState = ApprovalStateEnum.申请中;

    public enum ApprovalTypeEnum {

        发货,

        出库

    }

    public enum ApprovalStateEnum {

        申请中,

        已审批,

        不通过

    }

}
