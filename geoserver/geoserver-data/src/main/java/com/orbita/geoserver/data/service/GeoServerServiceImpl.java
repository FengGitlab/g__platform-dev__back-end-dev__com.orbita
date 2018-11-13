package com.orbita.geoserver.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.geoserver.core.calibrate.CalibrateParam;
import com.orbita.geoserver.core.service.CalibrateService;
import com.orbita.geoserver.core.service.GeoServerService;
import com.orbita.geoserver.core.util.EmptyUtils;
import com.orbita.geoserver.core.util.GeoFileUtils;
import com.orbita.geoserver.core.util.GeoServerUtils;
import com.orbita.geoserver.core.util.JsonUtils;
import it.geosolutions.geoserver.rest.GeoServerRESTManager;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Component
public class GeoServerServiceImpl implements GeoServerService {

    private static final String DATASTORE_TEMPLATE_PATH = "geoserver-template/datastore.xml";
    private static final String FEATURETYPE_TEMPLATE_PATH = "geoserver-template/featuretype.xml";
    private static final String LAYER_TEMPLATE_PATH = "geoserver-template/layer.xml";
    private static final String COVERAGESTORE_TEMPLATE_PATH = "geoserver-template/coveragestore.xml";
    private static final String COVERAGE_TEMPLATE_PATH = "geoserver-template/coverage.xml";

    private final String DEFAULT_SRS;
    private final String EXCLUDED_DIR_REGEX;
    private final String GEOSERVER_DATA_DIR;
    private final String LOCAL_IMAGE_DIR;
    private final Boolean IS_OVERWRITE;
    private final GeoServerRESTManager MANAGER;

    private final List<Map<String, String>> GEOSERVER_REFRESH_LIST;

    @Autowired
    @SuppressWarnings("unchecked")
    public GeoServerServiceImpl(ConfigService configService) {
        DEFAULT_SRS = configService.get("default_srs");
        EXCLUDED_DIR_REGEX = configService.get("excluded_dir_regex");
        GEOSERVER_DATA_DIR = configService.get("geoserver_data_dir");
        LOCAL_IMAGE_DIR = configService.get("local_image_dir");
        IS_OVERWRITE = Boolean.valueOf(configService.get("geoserver_is_overwrite"));
        MANAGER = GeoServerUtils.getManager(
                configService.get("geoserver_url"),
                configService.get("geoserver_usr"),
                configService.get("geoserver_pwd"));
        GEOSERVER_REFRESH_LIST = (List<Map<String, String>>) JsonUtils.readList(configService.get("geoserver.refresh"));
    }

    @Override
    public Map<String, List<String>> publishLocalShps() {
        try {
            Map<String, List<String>> layers = new HashMap<>();
            File localImageDir = new File(Objects.requireNonNull(LOCAL_IMAGE_DIR));
            File[] files = localImageDir.listFiles();
            List<String> excludes = Arrays.stream(EXCLUDED_DIR_REGEX.split(",")).map(String::trim).collect(Collectors.toList());
            Arrays.asList(Objects.requireNonNull(files)).forEach(file -> {
                if (file.isDirectory()) {
                    String workspace = file.getName();
                    GeoServerUtils.createWorkspace(MANAGER, workspace);
                    List<String> layersInWorkspace = new ArrayList<>();
                    List<String> shpFilePaths = GeoFileUtils.deepFindAllShpFiles(file.getAbsolutePath(), excludes);
                    shpFilePaths.forEach(shpFilePath -> {
                        try {
                            layersInWorkspace.add(publishLocalShp(workspace, shpFilePath));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
                    layers.put(workspace, layersInWorkspace);
                }
            });
            MANAGER.getPublisher().reload();
            reloadAll();
            return layers;
        } catch (NullPointerException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String publishLocalShp(String workspace, String path) throws IOException {
        String srs = DEFAULT_SRS;
        if (EmptyUtils.isEmpty(srs)) {
            srs = GeoFileUtils.getShpSRSFromPrj(path.replace(".shp", ".prj"));
        }
        if (EmptyUtils.isEmpty(srs)) {
            srs = GeoFileUtils.getShpSRSFromShp(path);
        }
        if (EmptyUtils.isEmpty(srs)) {
            srs = "EPSG:4326";
        }
        String dataStoreTemplate = readTemplate(DATASTORE_TEMPLATE_PATH);
        String featureTypeTemplate = readTemplate(FEATURETYPE_TEMPLATE_PATH);
        String layerTemplate = readTemplate(LAYER_TEMPLATE_PATH);

        return GeoServerUtils.createShpLocalXml(
                workspace,
                path,
                GEOSERVER_DATA_DIR,
                dataStoreTemplate,
                featureTypeTemplate,
                layerTemplate,
                IS_OVERWRITE,
                srs);
    }

    @Override
    public String publishLocalTif(String workspace, String path) throws IOException {
        String srs = DEFAULT_SRS;
        if (EmptyUtils.isEmpty(srs)) {
            srs = GeoFileUtils.getShpSRSFromPrj(path.replace(".shp", ".prj"));
        }
        if (EmptyUtils.isEmpty(srs)) {
            srs = GeoFileUtils.getShpSRSFromShp(path);
        }
        if (EmptyUtils.isEmpty(srs)) {
            srs = "EPSG:4326";
        }
        String coveragestoreTemplate = readTemplate(COVERAGESTORE_TEMPLATE_PATH);
        String coverageTemplate = readTemplate(COVERAGE_TEMPLATE_PATH);
        String layerTemplate = readTemplate(LAYER_TEMPLATE_PATH);
        return GeoServerUtils.createTifLocalXml(
                workspace,
                path,
                GEOSERVER_DATA_DIR,
                coveragestoreTemplate,
                coverageTemplate,
                layerTemplate,
                IS_OVERWRITE,
                srs);
    }

    private String readTemplate(String path) throws IOException {
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(path);
        return IOUtils.toString(inputStream, "UTF-8");
    }

    @Override
    public void asyncPublishLocalShpsAndAddToGroup() {
        new Thread(() -> {
            Map<String, List<String>> layerMap = publishLocalShps();
            layerMap.forEach((workspace, layers) -> addToLayerGroup(workspace, workspace, layers));
        }).start();
    }

    @Override
    public void updateLayerGroups(Map<String, List<String>> layers) {
        if (EmptyUtils.isNotEmpty(layers)) {
            layers.forEach((k, v) -> GeoServerUtils.addToLayerGroup(MANAGER, k, k, v));
        }
    }

    @Override
    public Boolean publishShp(String workspace, String zipPath, String srs, String style) {
        return GeoServerUtils.publishShp(
                MANAGER,
                workspace,
                zipPath,
                srs,
                style);
    }

    @Override
    public Boolean publishShp(String workspace, String zipPath) {
        return GeoServerUtils.publishShp(
                MANAGER,
                workspace,
                zipPath);
    }

    @Override
    public Boolean publishTif(String workspace, String tifPath, String srs, String style) {
        return GeoServerUtils.publishTif(
                MANAGER,
                workspace,
                tifPath,
                srs,
                style);
    }

    @Override
    public Boolean publishTif(String workspace, String tifPath) {
        return GeoServerUtils.publishTif(
                MANAGER,
                workspace,
                tifPath);
    }

    @Override
    public void removeLayer(String workspace, String layerName) {
        GeoServerUtils.removeLayer(
                MANAGER,
                workspace,
                layerName);
    }

    @Override
    public Boolean createWorkspace(String workspace) {
        return GeoServerUtils.createWorkspace(
                MANAGER,
                workspace);
    }

    @Override
    public Boolean addToLayerGroup(String workspace, String layerGroup, List<String> layers) {
        return GeoServerUtils.addToLayerGroup(
                MANAGER,
                workspace,
                layerGroup,
                layers);
    }

    @Override
    public Boolean setLayerGroup(String workspace, String layerGroup, List<String> layers) {
        return GeoServerUtils.setLayerGroup(
                MANAGER,
                workspace,
                layerGroup,
                layers);
    }

    @Override
    public Boolean removeLayerGroup(String layerGroupName) {
        return GeoServerUtils.removeLayerGroup(
                MANAGER,
                layerGroupName);
    }

    @Override
    public Double[] getLayerCenter(String workspace, String layerName) {
        return GeoServerUtils.getLayerCenter(
                MANAGER,
                workspace,
                layerName);
    }

    @Override
    public Integer[] readTifCenter(String tifPath) {
        return GeoServerUtils.readTifCenter(tifPath);
    }

    @Override
    public Double[] readTfwCenter(String tifPath) {
        return GeoServerUtils.readTfwCenter(tifPath);
    }

    @Override
    public String getLayerSRS(String workspace, String layerName) {
        return GeoServerUtils.getLayerSRS(
                MANAGER,
                workspace,
                layerName);
    }

    @Override
    public void reloadAll() {
        GEOSERVER_REFRESH_LIST.forEach(geoserver -> {
            GeoServerUtils
                    .getManager(geoserver.get("server"), geoserver.get("username"), geoserver.get("password"))
                    .getPublisher()
                    .reload();
        });
        MANAGER.getPublisher().reload();
    }

    @Override
    public void removeWorkspace(String workspace) {
        MANAGER.getPublisher().removeWorkspace(workspace, true);
    }

}
