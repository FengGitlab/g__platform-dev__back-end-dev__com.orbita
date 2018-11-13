package com.orbita.satellite.core.base.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.satellite.core.base.annotation.MetaData;
import com.orbita.satellite.core.view.SatelliteJsonViews;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
public abstract class BaseMongoEntity implements Serializable {

    @Id
    @JsonView(SatelliteJsonViews.Public.class)
    private String id;

    @MetaData(value = "更新时间")
    @JsonView(SatelliteJsonViews.Public.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", locale = "zh", timezone = "GMT+8")
    private Date updateTime = new Date();

    @MetaData(value = "创建时间")
    @JsonView(SatelliteJsonViews.Public.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", locale = "zh", timezone = "GMT+8")
    private Date createTime = new Date();

    @MetaData(value = "禁用标识")
    @JsonView(SatelliteJsonViews.Admin.class)
    private Boolean disabled = Boolean.FALSE;

}