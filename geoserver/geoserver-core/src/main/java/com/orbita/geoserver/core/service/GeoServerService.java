package com.orbita.geoserver.core.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface GeoServerService {

    /**
     * 发布本地Shp文件，请先配置application.properties
     */
    Map<String, List<String>> publishLocalShps();

    String publishLocalShp(String workspace, String path) throws IOException;

    String publishLocalTif(String workspace, String path) throws IOException;

    void asyncPublishLocalShpsAndAddToGroup();

    /**
     * 更新图层组，以添加的模式将图层加入图层组
     *
     * @param layers 以图层组名为KEY，图层名列表为VALUE
     */
    void updateLayerGroups(Map<String, List<String>> layers);

    /**
     * 发布shp文件
     *
     * @param workspace 工作空间
     * @param zipPath   shp文件.zip压缩包路径
     * @param srs       坐标系
     * @param style     样式
     */
    Boolean publishShp(String workspace, String zipPath, String srs, String style);

    /**
     * 发布shp文件
     *
     * @param workspace 工作空间
     * @param zipPath   shp文件zip压缩包
     */
    Boolean publishShp(String workspace, String zipPath);

    /**
     * 发布tif文件
     *
     * @param workspace
     * @param tifPath   .tif文件路径
     * @param srs       坐标系
     * @param style     样式
     */
    Boolean publishTif(String workspace, String tifPath, String srs, String style);

    /**
     * 发布tif文件
     *
     * @param workspace 工作空间
     * @param tifPath   .tif文件路径
     * @return
     */
    Boolean publishTif(String workspace, String tifPath);

    /**
     * 删除图层
     *
     * @param workspace 工作空间
     * @param layer     图层名
     */
    void removeLayer(String workspace, String layer);

    /**
     * 创建工作空间
     *
     * @param workspace 工作空间名
     */
    Boolean createWorkspace(String workspace);

    /**
     * 将图层加入图层组
     *
     * @param workspace  工作空间
     * @param layerGroup 图层组
     * @param layers     图层列表
     */
    Boolean addToLayerGroup(String workspace, String layerGroup, List<String> layers);

    /**
     * 设置图层组的图层
     *
     * @param workspace  工作空间
     * @param layerGroup 图层组
     * @param layers     图层列表
     */
    Boolean setLayerGroup(String workspace, String layerGroup, List<String> layers);

    /**
     * 移除图层组
     *
     * @param layerGroup 图层组名
     */
    Boolean removeLayerGroup(String layerGroup);

    /**
     * 从GeoServer获取图层中心点
     *
     * @param workspace 工作空间
     * @param layer     图层名
     */
    Double[] getLayerCenter(String workspace, String layer);

    Integer[] readTifCenter(String tifPath);

    Double[] readTfwCenter(String tifPath);

    /**
     * 从GeoServer获取图层坐标系
     *
     * @param workspace 工作空间
     * @param layer     图层名
     */
    String getLayerSRS(String workspace, String layer);

    /**
     * 刷新所有GeoServer
     */
    void reloadAll();

    void removeWorkspace(String workspace);
}
