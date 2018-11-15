package com.orbita.obdreq.core.data.entity;

import com.orbita.obdreq.core.annotation.MetaData;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MetaData("发货合同")
public class DeliveryContract {

    @MetaData("合同编号")
    private String contractNumber;

    @MetaData("产品/项目名称")
    private String productName;

    @MetaData("备注")
    private String remarks;

}
