package com.orbita.satellite.core.data.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.satellite.core.base.annotation.MetaData;
import com.orbita.satellite.core.base.entity.BaseMongoEntity;
import com.orbita.satellite.core.util.EmptyUtils;
import com.orbita.satellite.core.util.GeoUtils;
import com.orbita.satellite.core.view.SatelliteJsonViews;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@MetaData(value = "地面站")
@Document(collection = "satellite_ground_station")
public class GroundStation extends BaseMongoEntity {

    @MetaData(value = "站名", comments = "正式命名")
    @JsonView({SatelliteJsonViews.Public.class})
    private String stationName;

    @MetaData(value = "显示名", comments = "用于非正式命名")
    @JsonView({SatelliteJsonViews.Public.class})
    private String displayName;

    @MetaData(value = "位置", comments = "经纬度")
    @JsonView({SatelliteJsonViews.Public.class})
    private Point location;

    @MetaData(value = "半径", comments = "卫星通讯距离")
    @JsonView({SatelliteJsonViews.Public.class})
    private Double radius;

    @MetaData(value = "建设状态", comments = "")
    @JsonView({SatelliteJsonViews.Public.class})
    private StationStatusEnum stationStatus;

    /**
     * 画圆
     *
     * @return
     */
    @JsonView({SatelliteJsonViews.Public.class})
    public List<Double[]> getCircle() {
        if (this.location != null && this.radius != null) {
            double lng = location.getX();
            double lat = location.getY();
            return GeoUtils.circle(lng, lat, radius);
        } else {
            return null;
        }
    }

    public String getLocationDisplay() {
        return location == null ? null : location.getX() + ", " + location.getY();
    }

    public void setLocationDisplay(String coordinatesStr) {
        if (EmptyUtils.isNotEmpty(coordinatesStr)) {
            List<Double> coordinates = Arrays.stream(coordinatesStr.split(",")).map(String::trim).map(
                    Double::parseDouble).collect(Collectors.toList());
            this.location = new Point(coordinates.get(0), coordinates.get(1));
        }
    }

    @Getter
    public enum StationStatusEnum {
        BUILT("已建设"),
        BUIDING("建设中"),
        PLANNED("已计划"),
        PLANING("计划中");

        private String comment;

        StationStatusEnum(String comment) {
            this.comment = comment;
        }
    }

}
