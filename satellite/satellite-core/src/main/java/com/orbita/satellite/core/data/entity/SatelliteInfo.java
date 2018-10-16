package com.orbita.satellite.core.data.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.satellite.core.base.annotation.MetaData;
import com.orbita.satellite.core.base.entity.BaseMongoEntity;
import com.orbita.satellite.core.view.SatelliteJsonViews;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Getter
@Setter
@MetaData(value = "卫星")
@Document(collection = "satellite_info")
@CompoundIndexes({
        @CompoundIndex(name = "index_satelliteID", def = "{'satelliteID':1}"),
        @CompoundIndex(name = "index_code", def = "{'code':1}")})
public class SatelliteInfo extends BaseMongoEntity {

    @MetaData(value = "卫星标识")
    @JsonView({SatelliteJsonViews.Public.class})
    private String satelliteID;

    @MetaData(value = "分辨率")
    @JsonView({SatelliteJsonViews.Public.class})
    private Double resolution;

    @MetaData(value = "幅宽（米）")
    @JsonView({SatelliteJsonViews.Public.class})
    private Double width;

    @MetaData(value = "卫星显示名")
    @JsonView({SatelliteJsonViews.Public.class})
    private String displayName;

    @MetaData(value = "卫星代码")
    @JsonView({SatelliteJsonViews.Public.class})
    private String code;

    @MetaData(value = "是否写入到txt")
    @JsonView({SatelliteJsonViews.Public.class})
    private Boolean isWrite = Boolean.TRUE;

    @MetaData(value = "TLE参数")
    @JsonView({SatelliteJsonViews.Admin.class})
    private List<String> tle;

    @Transient
    @JsonView({SatelliteJsonViews.Admin.class})
    private Sensor sensor;

}
