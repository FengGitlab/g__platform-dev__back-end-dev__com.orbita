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
@MetaData("出库单")
@Document(collection = "req_extracting_form")
@CompoundIndexes({@CompoundIndex(name = "index_serialNumber", def = "{'serialNumber':1}"),
        @CompoundIndex(name = "index_deliveryNumber", def = "{'deliveryNumber':1}")})
public class ExtractingForm extends BaseMongoEntity {

    @MetaData("编号")
    private String serialNumber;

    @MetaData("日期")
    private Date date;

    @MetaData("部门")
    private String department;

    @MetaData("发货申请单编号")
    private String deliveryNumber;

    @MetaData("用途")
    private List<String> purpose;

    @MetaData("出库方式")
    private List<String> extractingMethod;

    @MetaData("出库产品ID")
    private List<String> productIds;

    @MetaData("出库内容")
    private List<ExtractingSubstance> extractingSubstances;

    @MetaData("审核")
    private String auditor;

    @MetaData("领用")
    private String receiptor;

    @MetaData("发货")
    private String consignor;

    @MetaData("制单")
    private String lister;

}
