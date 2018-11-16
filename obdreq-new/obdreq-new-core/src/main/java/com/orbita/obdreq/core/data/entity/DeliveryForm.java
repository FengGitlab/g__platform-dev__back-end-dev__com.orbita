package com.orbita.obdreq.core.data.entity;

import com.orbita.obdreq.core.annotation.MetaData;
import com.orbita.obdreq.core.base.entity.BaseMongoEntity;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@MetaData("发货申请单")
@Document(collection = "req_delivery_form")
@CompoundIndexes({@CompoundIndex(name = "index_projectNumber", def = "{'projectNumber':1}")})
public class DeliveryForm extends BaseMongoEntity {

    @MetaData("项目编号")
    private String projectNumber;

    @MetaData("申请时间")
    private Date date;

    @MetaData("产品类型")
    private List<String> productType;

    @MetaData("申请人")
    private String applicant;

    @MetaData("所属部门")
    private String department;

    @MetaData("发货方式")
    private List<String> deliveryMethod;

    @MetaData("收货地址")
    private String address;

    @MetaData("邮编")
    private String zipCode;

    @MetaData("收货人")
    private String consignee;

    @MetaData("固定电话")
    private String fixedTel;

    @MetaData("移动电话")
    private String mobileTel;

    @MetaData("客户名称")
    private String customer;

    @MetaData("预计回款时间")
    private Date receiptDate;

    @MetaData("合同")
    private List<DeliveryContract> deliveryContracts;

    @MetaData("备注")
    private String remarks;

}
