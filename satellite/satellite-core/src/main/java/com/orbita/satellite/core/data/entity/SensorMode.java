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
@MetaData(value = "传感器工作模式")
@Document(collection = "satellite_sensor_mode")
@CompoundIndexes({
        @CompoundIndex(name = "index_value", def = "{'value':1}")})
public class SensorMode extends BaseMongoEntity {

    @MetaData(value = "显示名")
    @JsonView({SatelliteJsonViews.Public.class})
    private String displayName;

    @MetaData(value = "值")
    @JsonView({SatelliteJsonViews.Public.class})
    private String value;

    @MetaData(value = "对应的卫星")
    @JsonView({SatelliteJsonViews.Admin.class})
    private List<String> satelliteIds;

}
