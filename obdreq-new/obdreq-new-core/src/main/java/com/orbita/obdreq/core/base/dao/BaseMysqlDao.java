package com.orbita.obdreq.core.base.dao;

import com.orbita.obdreq.core.base.entity.BaseMysqlEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BaseMysqlDao<T extends BaseMysqlEntity> extends JpaRepository<T, Long> {

}
