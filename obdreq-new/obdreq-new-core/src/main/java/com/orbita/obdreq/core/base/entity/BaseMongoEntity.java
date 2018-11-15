package com.orbita.obdreq.core.base.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.obdreq.core.annotation.MetaData;
import com.orbita.obdreq.core.view.ReqJsonViews;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
public abstract class BaseMongoEntity implements Serializable {

    @Id
    @JsonView(ReqJsonViews.Public.class)
    private String id;

    @MetaData(value = "更新时间")
    @JsonView(ReqJsonViews.Public.class)
    private Date updateTime = new Date();

    @MetaData(value = "创建时间")
    @JsonView(ReqJsonViews.Public.class)
    private Date createTime = new Date();

    @MetaData(value = "禁用标识")
    @JsonView(ReqJsonViews.Admin.class)
    private Boolean disabled = Boolean.FALSE;

}