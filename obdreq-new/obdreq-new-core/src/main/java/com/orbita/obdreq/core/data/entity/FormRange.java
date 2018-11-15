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

@Getter
@Setter
@Document(collection = "req_form_range")
@MetaData(value = "值域")
@CompoundIndexes({@CompoundIndex(name = "index_rangeType", def = "{'rangeType':1}")})
public class FormRange extends BaseMongoEntity {

    @MetaData(value = "显示名称")
    @JsonView(ReqJsonViews.Public.class)
    private String displayName;

    @MetaData(value = "值")
    @JsonView(ReqJsonViews.Public.class)
    private String value;

    @MetaData(value = "值域名")
    @JsonView(ReqJsonViews.Admin.class)
    private RangeTypeEnum rangeType;

    @Getter
    public enum RangeTypeEnum {
        @MetaData(value = "观测类型")
        OBSERVE("observeType", "观测类型"),

        @MetaData(value = "观测对象类型")
        TARGET("targetType", "观测对象类型"),

        @MetaData(value = "产品类型")
        PRODUCT("productType", "产品类型"),

        @MetaData(value = "产品级别")
        PROD_LEVEL("productLevel", "产品级别"),

        @MetaData(value = "产品格式")
        PROD_FMT("productFormat", "产品格式");

        private String fullName;
        private String displayName;

        RangeTypeEnum(String fullName, String displayName) {
            this.fullName = fullName;
            this.displayName = displayName;
        }
    }
}
