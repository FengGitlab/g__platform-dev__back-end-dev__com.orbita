package com.orbita.satellite.core.data.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.satellite.core.base.annotation.MetaData;
import com.orbita.satellite.core.base.entity.BaseMongoEntity;
import com.orbita.satellite.core.view.SatelliteJsonViews;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Getter
@Setter
@MetaData(value = "传感器")
@Document(collection = "satellite_sensor")
@CompoundIndexes({
        @CompoundIndex(name = "index_sensorID", def = "{'sensorID':1}")})
public class Sensor extends BaseMongoEntity {

    @MetaData(value = "传感器显示名")
    @JsonView({SatelliteJsonViews.Public.class})
    private String displayName;

    @MetaData(value = "传感器标识")
    @JsonView({SatelliteJsonViews.Public.class})
    private String sensorID;

    @MetaData(value = "对应的卫星")
    @JsonView({SatelliteJsonViews.Admin.class})
    private List<String> satelliteIds;

}
