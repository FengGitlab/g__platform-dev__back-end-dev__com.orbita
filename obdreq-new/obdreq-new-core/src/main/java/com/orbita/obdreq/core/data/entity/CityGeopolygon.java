package com.orbita.obdreq.core.data.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.obdreq.core.annotation.MetaData;
import com.orbita.obdreq.core.base.entity.BaseMongoEntity;
import com.orbita.obdreq.core.view.ReqJsonViews;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Getter
@Setter
@Document(collection = "req_city_geopolygon")
@CompoundIndexes({@CompoundIndex(name = "index_update_time", def = "{'update_time':-1}"),
        @CompoundIndex(name = "index_admincode", def = "{'admincode':-1}")})
@MetaData("城市geoPolygon")
public class CityGeopolygon extends BaseMongoEntity {

    @JsonView(ReqJsonViews.Public.class)
    @Field("admincode")
    private String admincode;

    @JsonView(ReqJsonViews.Public.class)
    @Field("name")
    private String name;

    @JsonView(ReqJsonViews.Public.class)
    @Field("proadcode")
    private String proadcode;

    @JsonView(ReqJsonViews.Public.class)
    @Field("cityadcode")
    private String cityadcode;

    @JsonView(ReqJsonViews.Public.class)
    @Field("cityname")
    private String cityname;

    @JsonView(ReqJsonViews.Public.class)
    @Field("pinyin")
    private String pinyin;

    @JsonView(ReqJsonViews.Public.class)
    @Field("pysx")
    private String pysx;

    @JsonView(ReqJsonViews.Public.class)
    @Field("proname")
    private String proname;

    @JsonView(ReqJsonViews.Public.class)
    @Field("shapeLeng")
    private String shapeLeng;

    @JsonView(ReqJsonViews.Public.class)
    @Field("shapeArea")
    private double shapeArea;

    @JsonView(ReqJsonViews.Public.class)
    @Field("geom")
    private String geom;

    @JsonView(ReqJsonViews.Public.class)
    @Field("pointGeom")
    private String pointGeom;

    @JsonView(ReqJsonViews.Public.class)
    @Field("isHandleCoverRate")
    private int isHandleCoverRate;

}
