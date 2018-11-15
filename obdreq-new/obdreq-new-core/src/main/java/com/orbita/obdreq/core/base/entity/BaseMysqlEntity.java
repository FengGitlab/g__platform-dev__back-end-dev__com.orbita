package com.orbita.obdreq.core.base.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.obdreq.core.annotation.MetaData;
import com.orbita.obdreq.core.view.ReqJsonViews;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.MappedSuperclass;
import java.util.Date;

@Getter
@Setter
@MappedSuperclass
public abstract class BaseMysqlEntity {

    @MetaData("主键")
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JsonView(ReqJsonViews.Public.class)
    private Long id;

    @MetaData(value = "更新时间")
    @JsonView(ReqJsonViews.Public.class)
    @JsonFormat(pattern = "yyyyMMddHHmmss")
    private Date updateTime = new Date();

    @MetaData(value = "创建时间")
    @JsonView(ReqJsonViews.Public.class)
    @JsonFormat(pattern = "yyyyMMddHHmmss")
    private Date createTime = new Date();

    @MetaData(value = "禁用标识")
    @JsonView(ReqJsonViews.Admin.class)
    private Boolean disabled = Boolean.FALSE;

}
