package com.orbita.obdreq.core.data.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import com.orbita.obdreq.core.annotation.MetaData;
import com.orbita.obdreq.core.base.entity.BaseMysqlEntity;
import com.orbita.obdreq.core.view.ReqJsonViews;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;
import java.util.List;

@Getter
@Setter
@MetaData("城市")
@Entity
@Table(name = "req_city")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class City extends BaseMysqlEntity {

    @JsonView(ReqJsonViews.Public.class)
    @MetaData("代码")
    @Column(nullable = false, length = 32)
    private String code;

    @JsonView(ReqJsonViews.Public.class)
    @MetaData("名字")
    @Column(nullable = false, length = 32)
    private String name;

    @JsonView(ReqJsonViews.Public.class)
    @MetaData("拼音")
    @Column(length = 128)
    private String pinying;

    @JsonView(ReqJsonViews.Public.class)
    @MetaData("简称")
    @Column(length = 32)
    private String jianchen;

    @MetaData(value = "父节点")
    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private City parent;

    @Transient
    private List<City> children;

}
