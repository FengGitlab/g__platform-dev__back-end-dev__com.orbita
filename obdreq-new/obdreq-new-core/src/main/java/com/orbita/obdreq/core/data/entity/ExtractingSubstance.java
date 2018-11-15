package com.orbita.obdreq.core.data.entity;

import com.orbita.obdreq.core.annotation.MetaData;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@MetaData("出库内容")
public class ExtractingSubstance {

    @MetaData("内容类型")
    private List<String> substanceType;

    @MetaData("影像产品类型")
    private List<String> imageTypes;

    @MetaData("具体要求")
    private String specificRequirement;

}