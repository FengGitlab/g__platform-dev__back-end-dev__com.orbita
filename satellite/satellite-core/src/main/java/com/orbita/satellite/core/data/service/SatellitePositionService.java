package com.orbita.satellite.core.data.service;

import com.orbita.satellite.core.base.service.BaseMongoService;
import com.orbita.satellite.core.data.entity.SatellitePosition;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface SatellitePositionService extends BaseMongoService<SatellitePosition> {

    /**
     * 计算卫星轨道数据并存入数据库
     *
     * @param start 开始时间
     * @param stop  结束时间
     * @param step  时间间隔，单位为毫秒
     */
    void calcAll(Date start, Date stop, Long step);

    /**
     * 预测卫星能拍摄定点的时间，与卫星的幅宽有关。
     *
     * @param longitude 经度
     * @param latitude  纬度
     * @param code      卫星代码
     * @return 一组包含开始覆盖时间和结束覆盖时间的列表
     */
    List<Date[]> findPass(Double longitude, Double latitude, String code);

    /**
     * 获取一条从经度-180度至180度的线
     *
     * @param code 卫星代码
     * @param curr 当前（可以设定任意时间）时间
     * @param step 时间间隔，单位为毫秒
     * @return 轨道信息
     */
    Map<String, Object> findCycle(String code, Date curr, Long step);

}
