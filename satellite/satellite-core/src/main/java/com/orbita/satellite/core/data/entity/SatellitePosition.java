package com.orbita.satellite.core.data.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.satellite.core.base.annotation.MetaData;
import com.orbita.satellite.core.base.entity.BaseMongoEntity;
import com.orbita.satellite.core.view.SatelliteJsonViews;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@Document(collection = "satellite_position")
@MetaData(value = "卫星位置")
@CompoundIndexes({
        @CompoundIndex(name = "index_id", def = "{'_id': 1}"),
        @CompoundIndex(name = "index_code", def = "{'code':1}"),
        @CompoundIndex(name = "index_passTime", def = "{'passTime':1}"),
        @CompoundIndex(name = "location_2dsphere", def = "{'location':'2dsphere'}")})
public class SatellitePosition extends BaseMongoEntity {

    @MetaData(value = "卫星代码")
    @JsonView({SatelliteJsonViews.Admin.class})
    private String code;

    @MetaData(value = "位置")
    @JsonView({SatelliteJsonViews.Admin.class})
    private Point location;

    @MetaData(value = "高度")
    @JsonView({SatelliteJsonViews.Admin.class})
    private Double altitude;

    @MetaData(value = "太阳高度角")
    @JsonView({SatelliteJsonViews.Admin.class})
    private Double sunAngle;

    @MetaData(value = "过时")
    @JsonView({SatelliteJsonViews.Admin.class})
    private Date passTime;

}
