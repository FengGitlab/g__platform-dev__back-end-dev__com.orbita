package com.orbita.obdreq.core.data.entity;

import com.orbita.obdreq.core.annotation.MetaData;
import com.orbita.obdreq.core.base.entity.BaseMongoEntity;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@MetaData("需求取消")
@Document(collection = "req_cancel")
public class ReqCancel extends BaseMongoEntity {

    @MetaData(value = "需求标识号", comments = "USERID_YYYYMMDD_SERIALID")
    private String reqID;

    @MetaData(value = "生成时间", comments = "北京地方时, YYYY-MM-DDTHH:MM:SS.UUU")
    private Date cancelTime;

    @MetaData(value = "取消部门", comments = "")
    private String cancelUnitID;

    @MetaData(value = "取消原因", comments = "")
    private String cancelReason;

    @MetaData(value = "xml", comments = "")
    private String xml;
    
}
