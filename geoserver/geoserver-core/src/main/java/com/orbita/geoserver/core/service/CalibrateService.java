package com.orbita.geoserver.core.service;

import com.orbita.geoserver.core.calibrate.CalibrateParam;
import com.orbita.geoserver.core.calibrate.SpatialReference;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface CalibrateService {

    String TEMP_WORKSPACE = "calibrate_temp";

    /**
     * 发布临时Tif 和 Shp, Tif图tfw从Shp图中计算出
     *
     * @param tifPath       tif图路径
     * @param shpPath       shp图路径
     * @param generateTfw   是否已有tfw
     * @param useDefaultTfw 是否使用默认的tfw
     * @return 图层名
     */
    Map<String, String> publishTemp(String tifPath, String shpPath, Boolean generateTfw, Boolean useDefaultTfw) throws IOException;

    Double[] coorsToPixel(String tifPath, String shpPath, Double longitude, Double latitude) throws IOException;

    Integer[] readTifCenter(String tifPath);

    Double[] readTfwCenter(String tifPath);

    void writeTfw(String tifPath, String content) throws IOException;

    void writeTfw(String tifPath, List<CalibrateParam> calibrateParams)
            throws NegativeArraySizeException, IOException;

    void writeTfw(String tifPath, SpatialReference spatialReference)
            throws NegativeArraySizeException, IOException;

    /**
     * 通过tif图同目录下同名shp文件获取中心点
     *
     * @param tifPath tif图路径
     * @return 经纬度
     */
    Double[] getRoughCenterFromShp(String tifPath) throws IOException;

}
