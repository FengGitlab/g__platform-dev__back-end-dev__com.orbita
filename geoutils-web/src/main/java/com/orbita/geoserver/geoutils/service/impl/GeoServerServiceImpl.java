package com.orbita.geoserver.geoutils.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.orbita.geoserver.geoutils.service.GeoServerService;
import com.orbita.geoserver.geoutils.util.XmlUtils;
import it.geosolutions.geoserver.rest.GeoServerRESTManager;
import it.geosolutions.geoserver.rest.GeoServerRESTPublisher;
import it.geosolutions.geoserver.rest.GeoServerRESTReader;
import it.geosolutions.geoserver.rest.encoder.GSLayerGroupEncoder23;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.RandomUtils;
import org.geotools.referencing.CRS;
import org.jdom.JDOMException;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.cs.CoordinateSystem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;

@Service
public class GeoServerServiceImpl implements GeoServerService {

    public static final String DEFAULT_EPSG = "EPSG:4326";
    public static final String DEFAULT_CHARSET = "UTF-8";

    public static final String COVERAGE_TEMPLATE_PATH = "geoserver-templates/coverage.xml";
    public static final String COVERAGESTORE_TEMPLATE_PATH = "geoserver-templates/coveragestore.xml";
    public static final String DATASTORE_TEMPLATE_PATH = "geoserver-templates/datastore.xml";
    public static final String FEATURETYPE_TEMPLATE_PATH = "geoserver-templates/featuretype.xml";
    public static final String LAYER_TEMPLATE_PATH = "geoserver-templates/layer.xml";

    @Value("${geoserver.publish.default.srs}")
    private String defaultSrs;

    @Value("${geoserver.publish.data_dir}")
    private String geoServerDataDir;

    @Value("${geoserver.publish.workspace.shape}")
    private String shapeWorkspace;

    @Value("${geoserver.publish.workspace.tiff}")
    private String tiffWorkspace;

    @Value("${geoserver.publish.layergroup.shape}")
    private String shapeGroup;

    @Value("${geoserver.publish.layergroup.tiff}")
    private String tiffGroup;

    @Value("${geoserver.publish.path.excludes}")
    private List<String> geoserverPublishPathExcludes;

    @Value("${geoserver.publsih.local-root-path.shape}")
    private String localShapeRootPath;

    @Value("${geoserver.publsih.local-root-path.tiff}")
    private String localTiffRootPath;

    @Value("${geoserver.url}")
    private String geoServerUrl;

    @Value("${geoserver.usr}")
    private String geoServerUsr;

    @Value("${geoserver.pwd}")
    private String geoServerPwd;

    private GeoServerRESTManager manager;

    public GeoServerRESTManager getManager() throws MalformedURLException {
        if (manager == null) {
            manager = new GeoServerRESTManager(new URL(geoServerUrl), geoServerUsr, geoServerPwd);
        }
        return manager;
    }

    public GeoServerRESTPublisher getPublisher() throws MalformedURLException {
        return getManager().getPublisher();
    }

    public GeoServerRESTReader getReader() throws MalformedURLException {
        return getManager().getReader();
    }

    @Override
    public void asyncPublishLocalShapes() {
        new Thread(() -> publishLocalShapes(localShapeRootPath)).start();
    }

    @Override
    public void asyncPublishLocalTiffs() {
        new Thread(() -> publishLocalTiffs(localTiffRootPath)).start();
    }

    public void publishLocalShapes(String shapeRootPath) {
        List<String> shapePaths = deepFindAllShapeFiles(shapeRootPath, geoserverPublishPathExcludes);
        List<String> layerNames = new ArrayList<>();
        shapePaths.forEach(shapePath -> {
            try {
                layerNames.add(writeShapeTemplates(shapePath));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        reload();
        try {
            addToLayerGroup(shapeWorkspace, shapeGroup, layerNames);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void publishLocalTiffs(String tiffRootPath) {
        List<String> tiffPaths = deepFindAllTiffFiles(tiffRootPath, geoserverPublishPathExcludes);
        List<String> layerNames = new ArrayList<>();
        tiffPaths.forEach(tiffPath -> {
            try {
                layerNames.add(writeTiffTemplates(tiffPath));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        reload();
        try {
            addToLayerGroup(tiffWorkspace, tiffGroup, layerNames);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void reload() {
        try {
            getPublisher().reload();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
    }

    public String readTemplate(String templatePath) throws IOException {
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(templatePath);
        return IOUtils.toString(Objects.requireNonNull(inputStream), "UTF-8");
    }

    public String mapTemplate(String template, Map<String, Object> params) {
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            template = template.replace(String.format("${%s}", entry.getKey()), String.valueOf(entry.getValue()));
        }
        return template;
    }

    public void addToLayerGroup(String workspace, String groupName, List<String> layerNames) throws IOException {
        GSLayerGroupEncoder23 layerGroupEncoder = new GSLayerGroupEncoder23();
        Set<String> existLayerNames = new HashSet<>(layerNames);
        if (getReader().existsLayerGroup(workspace, groupName)) {
            try {
                getReader().getLayerGroup(groupName).getLayerList().forEach(layer -> existLayerNames.add(layer.getName()));
                existLayerNames.forEach(layerGroupEncoder::addLayer);
                getPublisher().configureLayerGroup(workspace, groupName, layerGroupEncoder);
            } catch (MalformedURLException e) {
                e.printStackTrace();
            }
        } else {
            existLayerNames.forEach(layerGroupEncoder::addLayer);
            getPublisher().createLayerGroup(workspace, groupName, layerGroupEncoder);
        }
    }

    public String writeShapeTemplates(String shapePath) throws IOException {
        String normalGeoServerDataDir = FilenameUtils.normalize(geoServerDataDir, true);
        String name = FilenameUtils.getBaseName(shapePath) + "_shp";
        String newXmlRootPath = normalGeoServerDataDir + "/workspaces/" + shapeWorkspace + "/" + name;
        String newDataStoreXmlPath = newXmlRootPath + "/datastore.xml";
        String newFeatureTypeXmlPath = newXmlRootPath + "/" + name + "/featuretype.xml";
        String newLayerXmlPath = newXmlRootPath + "/" + name + "/layer.xml";

        Map<String, Object> params = generateShapeParams(shapePath);
        String dataStoreContent = mapTemplate(readTemplate(DATASTORE_TEMPLATE_PATH), params);
        String featureTypeContent = mapTemplate(readTemplate(FEATURETYPE_TEMPLATE_PATH), params);
        String layerContent = mapTemplate(readTemplate(LAYER_TEMPLATE_PATH), params);

        FileUtils.writeStringToFile(new File(newDataStoreXmlPath), dataStoreContent, DEFAULT_CHARSET);
        FileUtils.writeStringToFile(new File(newFeatureTypeXmlPath), featureTypeContent, DEFAULT_CHARSET);
        FileUtils.writeStringToFile(new File(newLayerXmlPath), layerContent, DEFAULT_CHARSET);

        return name;
    }

    public String writeTiffTemplates(String tiffPath) throws IOException {
        String normalGeoServerDataDir = FilenameUtils.normalize(geoServerDataDir, true);
        String name = FilenameUtils.getBaseName(tiffPath) + "_tif";
        String newXmlRootPath = normalGeoServerDataDir + "/workspaces/" + tiffWorkspace + "/" + name;
        String newCoverageStoreXmlPath = newXmlRootPath + "/coveragestore.xml";
        String newCoverageXmlPath = newXmlRootPath + "/" + name + "/coverage.xml";
        String newLayerXmlPath = newXmlRootPath + "/" + name + "/layer.xml";

        Map<String, Object> params = generateTiffParams(tiffPath);
        String coverageStoreContent = mapTemplate(readTemplate(COVERAGESTORE_TEMPLATE_PATH), params);
        String coverageContent = mapTemplate(readTemplate(COVERAGE_TEMPLATE_PATH), params);
        String layerContent = mapTemplate(readTemplate(LAYER_TEMPLATE_PATH), params);

        FileUtils.writeStringToFile(new File(newCoverageStoreXmlPath), coverageStoreContent, DEFAULT_CHARSET);
        FileUtils.writeStringToFile(new File(newCoverageXmlPath), coverageContent, DEFAULT_CHARSET);
        FileUtils.writeStringToFile(new File(newLayerXmlPath), layerContent, DEFAULT_CHARSET);

        return name;
    }

    public Map<String, Object> generateShapeParams(String shapePath) throws IOException {
        shapePath = FilenameUtils.normalize(shapePath, true);
        String normalGeoServerDataDir = FilenameUtils.normalize(geoServerDataDir, true);
        String name = FilenameUtils.getBaseName(shapePath) + "_shp";

        String storeId = "DataStoreInfoImpl-" + randomId();

        String storeName = name;

        if (!getReader().existsWorkspace(shapeWorkspace)) {
            getPublisher().createWorkspace(shapeWorkspace);
        }

        String workspaceId;
        try {
            String workspaceXmlPath = normalGeoServerDataDir + "/workspaces/" + shapeWorkspace + "/workspace.xml";
            String workspaceInfo = FileUtils.readFileToString(new File(workspaceXmlPath), DEFAULT_CHARSET);
            JSONObject workspaceJsonObject = XmlUtils.xml2Json(workspaceInfo);
            workspaceId = workspaceJsonObject.getJSONObject("workspace").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        String fileDir = shapePath;
        if (shapePath.startsWith(normalGeoServerDataDir)) {
            fileDir = shapePath.replace(normalGeoServerDataDir, "");
            if (fileDir.startsWith("/")) {
                fileDir = fileDir.replaceFirst("/", "");
            }
        }

        String resourceClass = "featureType";

        String resourceId = "FeatureTypeInfoImpl-" + randomId();

        String nativeName = FilenameUtils.getBaseName(shapePath);

        String namespaceId;
        try {
            String namespaceXmlPath = normalGeoServerDataDir + "/workspaces/" + shapeWorkspace + "/namespace.xml";
            String namespaceInfo = FileUtils.readFileToString(new File(namespaceXmlPath), DEFAULT_CHARSET);
            JSONObject namespaceJsonObject = XmlUtils.xml2Json(namespaceInfo);
            namespaceId = namespaceJsonObject.getJSONObject("namespace").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        String srs = defaultSrs;

        CoordinateSystem coordinateSystem;
        try {
            coordinateSystem = CRS.decode(srs).getCoordinateSystem();
        } catch (FactoryException e) {
            e.printStackTrace();
            throw new IOException("default srs is not supported");
        }
        double maxX = coordinateSystem.getAxis(1).getMaximumValue();
        double maxY = coordinateSystem.getAxis(0).getMaximumValue();
        double minX = coordinateSystem.getAxis(1).getMinimumValue();
        double minY = coordinateSystem.getAxis(0).getMinimumValue();

        String layerId = "LayerInfoImpl-" + randomId();

        String styleId;
        try {
            String styleXmlPath = normalGeoServerDataDir + "/styles/polygon.xml";
            String styleInfo = FileUtils.readFileToString(new File(styleXmlPath), DEFAULT_CHARSET);
            JSONObject styleJsonObject = XmlUtils.xml2Json(styleInfo);
            styleId = styleJsonObject.getJSONObject("style").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        String type = "VECTOR";

        Map<String, Object> params = new HashMap<>();
        params.put("storeId", storeId);
        params.put("storeName", storeName);
        params.put("workspaceId", workspaceId);
        params.put("namespaceId", namespaceId);
        params.put("fileDir", fileDir);

        params.put("resourceClass", resourceClass);
        params.put("resourceId", resourceId);
        params.put("name", name);
        params.put("nativeName", nativeName);
        params.put("srs", srs);
        params.put("maxX", maxX);
        params.put("maxY", maxY);
        params.put("minX", minX);
        params.put("minY", minY);

        params.put("layerId", layerId);
        params.put("styleId", styleId);
        params.put("type", type);

        return params;
    }


    public Map<String, Object> generateTiffParams(String tiffPath) throws IOException {
        tiffPath = FilenameUtils.normalize(tiffPath, true);
        String normalGeoServerDataDir = FilenameUtils.normalize(geoServerDataDir, true);
        String name = FilenameUtils.getBaseName(tiffPath) + "_tif";

        String storeId = "CoverageStoreInfoImpl-" + randomId();

        String storeName = name;

        if (!getReader().existsWorkspace(tiffWorkspace)) {
            getPublisher().createWorkspace(tiffWorkspace);
        }

        String workspaceId;
        try {
            String workspaceXmlPath = normalGeoServerDataDir + "/workspaces/" + tiffWorkspace + "/workspace.xml";
            String workspaceInfo = FileUtils.readFileToString(new File(workspaceXmlPath), DEFAULT_CHARSET);
            JSONObject workspaceJsonObject = XmlUtils.xml2Json(workspaceInfo);
            workspaceId = workspaceJsonObject.getJSONObject("workspace").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        String fileDir = tiffPath;
        if (tiffPath.startsWith(normalGeoServerDataDir)) {
            fileDir = tiffPath.replace(normalGeoServerDataDir, "");
            if (fileDir.startsWith("/")) {
                fileDir = fileDir.replaceFirst("/", "");
            }
        }

        String resourceClass = "coverage";
        String resourceId = "CoverageInfoImpl-" + randomId();

        String namespaceId;
        try {
            String namespaceXmlPath = normalGeoServerDataDir + "/workspaces/" + tiffWorkspace + "/namespace.xml";
            String namespaceInfo = FileUtils.readFileToString(new File(namespaceXmlPath), DEFAULT_CHARSET);
            JSONObject namespaceJsonObject = XmlUtils.xml2Json(namespaceInfo);
            namespaceId = namespaceJsonObject.getJSONObject("namespace").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        String srs = defaultSrs;

        CoordinateSystem coordinateSystem;
        try {
            coordinateSystem = CRS.decode(srs).getCoordinateSystem();
        } catch (FactoryException e) {
            e.printStackTrace();
            throw new IOException("default srs is not supported");
        }
        double maxX = coordinateSystem.getAxis(1).getMaximumValue();
        double maxY = coordinateSystem.getAxis(0).getMaximumValue();
        double minX = coordinateSystem.getAxis(1).getMinimumValue();
        double minY = coordinateSystem.getAxis(0).getMinimumValue();

        String layerId = "LayerInfoImpl-" + randomId();

        String styleId;
        try {
            String styleXmlPath = normalGeoServerDataDir + "/styles/raster.xml";
            String styleInfo = FileUtils.readFileToString(new File(styleXmlPath), DEFAULT_CHARSET);
            JSONObject styleJsonObject = XmlUtils.xml2Json(styleInfo);
            styleId = styleJsonObject.getJSONObject("style").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        String type = "RASTER";

        Map<String, Object> params = new HashMap<>();
        params.put("storeId", storeId);
        params.put("storeName", storeName);
        params.put("workspaceId", workspaceId);
        params.put("namespaceId", namespaceId);
        params.put("fileDir", fileDir);

        params.put("resourceClass", resourceClass);
        params.put("resourceId", resourceId);
        params.put("name", name);
        params.put("srs", srs);
        params.put("maxX", maxX);
        params.put("maxY", maxY);
        params.put("minX", minX);
        params.put("minY", minY);

        params.put("layerId", layerId);
        params.put("styleId", styleId);
        params.put("type", type);

        return params;
    }

    public static List<String> deepFindAllShapeFiles(String root, List<String> excludes) {
        List<String> shps = new ArrayList<>();
        deepFindFiles(shps, new File(root), ".shp", excludes);
        return shps;
    }

    public static List<String> deepFindAllTiffFiles(String root, List<String> excludes) {
        List<String> tifs = new ArrayList<>();
        deepFindFiles(tifs, new File(root), ".tif", excludes);
        return tifs;
    }


    private static void deepFindFiles(List<String> container, File root, String extension, List<String> excludes) {
        for (String exclude : excludes) {
            if (root.getName().matches(exclude)) {
                return;
            }
        }
        if (root.isDirectory()) {
            File[] files = root.listFiles();
            if (files != null && files.length > 0) {
                Arrays.stream(files).forEach(file -> {
                    deepFindFiles(container, file, extension, excludes);
                });
            }
        } else if (root.isFile() && root.getName().endsWith(extension)) {
            container.add(root.getAbsolutePath());
        }
    }

    private static String randomId() {
        return Long.toHexString(RandomUtils.nextLong(0x1000000L, 0xFFFFFFFFL))
                + ":"
                + Long.toHexString(RandomUtils.nextLong(0x10000000000L, 0xFFFFFFFFFFFL))
                + ":-"
                + Long.toHexString(RandomUtils.nextLong(0x1000L, 0xFFFFL));
    }

}
