package com.orbita.commons.geo.geoserver;

import com.alibaba.fastjson.JSONObject;
import com.orbita.commons.geo.util.XmlUtils;
import it.geosolutions.geoserver.rest.GeoServerRESTManager;
import it.geosolutions.geoserver.rest.GeoServerRESTPublisher;
import it.geosolutions.geoserver.rest.GeoServerRESTReader;
import it.geosolutions.geoserver.rest.encoder.GSResourceEncoder;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.RandomUtils;
import org.geotools.referencing.CRS;
import org.jdom.JDOMException;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.cs.CoordinateSystem;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class GeoServerUtils {

    public static final String DEFAULT_CHARSET = "UTF-8";
    public static final String DEFAULT_EPSG = "EPSG:4326";
    public static final String DEFAULT_TIFF_STYLE = "";
    public static final String DEFAULT_SHAPE_STYLE = "";
    public static final double[] DEFAULT_BBOX = new double[]{180.0, 90.0, -180.0, -90.0};

    public static final String COVERAGE_TEMPLATE_PATH = "geoserver-templates/coverage.xml";
    public static final String COVERAGESTORE_TEMPLATE_PATH = "geoserver-templates/coveragestore.xml";
    public static final String DATASTORE_TEMPLATE_PATH = "geoserver-templates/datastore.xml";
    public static final String FEATURETYPE_TEMPLATE_PATH = "geoserver-templates/featuretype.xml";
    public static final String LAYER_TEMPLATE_PATH = "geoserver-templates/layer.xml";

    public static GeoServerRESTManager getManager(String url, String usr, String pwd) throws IOException {
        return new GeoServerRESTManager(new URL(url), usr, pwd);
    }

    public static Boolean createWorkspace(GeoServerRESTManager manager, String workspaceName) {
        return manager.getReader().existsWorkspace(workspaceName) || manager.getPublisher().createWorkspace(workspaceName);
    }

    public static void removeLayer(GeoServerRESTManager manager, String workspace, String layerName) {
        GeoServerRESTPublisher publisher = manager.getPublisher();
        GeoServerRESTReader reader = manager.getReader();

        if (reader.existsLayer(workspace, layerName)) {
            publisher.removeLayer(workspace, layerName);
        }
        if (reader.existsCoveragestore(workspace, layerName)) {
            publisher.removeCoverageStore(workspace, layerName, true);
        }
        if (reader.existsDatastore(workspace, layerName)) {
            publisher.removeDatastore(workspace, layerName, true);
        }
    }

    public static Boolean publishShape(GeoServerRESTManager manager,
                                       String workspace,
                                       String layerName,
                                       String zipPath,
                                       String srs,
                                       String style) throws IOException {

        File zipFile = new File(zipPath);
        if (manager.getReader().existsLayer(workspace, layerName)) {
            throw new IOException(workspace + ":" + layerName + " already exists");
        }
        createWorkspace(manager, workspace);
        return manager.getPublisher().publishShp(workspace, layerName, layerName, zipFile, srs, style);

    }

    public static Boolean publishTiff(GeoServerRESTManager manager,
                                      String workspace,
                                      String layerName,
                                      String filePath,
                                      String srs,
                                      String style,
                                      double[] bbox) throws IOException {

        File file = new File(filePath);
        if (manager.getReader().existsLayer(workspace, layerName)) {
            throw new IOException(workspace + ":" + layerName + " already exists");
        }
        createWorkspace(manager, workspace);
        return manager.getPublisher().publishGeoTIFF(workspace,
                layerName,
                layerName,
                file,
                srs,
                GSResourceEncoder.ProjectionPolicy.FORCE_DECLARED,
                style,
                bbox);
    }

    public String writeShapeTemplates(GeoServerRESTManager manager,
                                      String geoServerDataDir,
                                      String workspace,
                                      String shapePath,
                                      String srs) throws IOException {

        String normalGeoServerDataDir = FilenameUtils.normalize(geoServerDataDir, true);
        String name = FilenameUtils.getBaseName(shapePath) + "_shp";
        String newXmlRootPath = normalGeoServerDataDir + "/workspaces/" + workspace + "/" + name;
        String newDataStoreXmlPath = newXmlRootPath + "/datastore.xml";
        String newFeatureTypeXmlPath = newXmlRootPath + "/" + name + "/featuretype.xml";
        String newLayerXmlPath = newXmlRootPath + "/" + name + "/layer.xml";

        Map<String, Object> params = generateShapeParams(manager, geoServerDataDir, workspace, shapePath, srs);
        String dataStoreContent = mapTemplate(readTemplate(DATASTORE_TEMPLATE_PATH), params);
        String featureTypeContent = mapTemplate(readTemplate(FEATURETYPE_TEMPLATE_PATH), params);
        String layerContent = mapTemplate(readTemplate(LAYER_TEMPLATE_PATH), params);

        FileUtils.writeStringToFile(new File(newDataStoreXmlPath), dataStoreContent, DEFAULT_CHARSET);
        FileUtils.writeStringToFile(new File(newFeatureTypeXmlPath), featureTypeContent, DEFAULT_CHARSET);
        FileUtils.writeStringToFile(new File(newLayerXmlPath), layerContent, DEFAULT_CHARSET);

        return name;
    }

    public String writeTiffTemplates(GeoServerRESTManager manager,
                                     String geoServerDataDir,
                                     String workspace,
                                     String tiffPath,
                                     String srs) throws IOException {

        String normalGeoServerDataDir = FilenameUtils.normalize(geoServerDataDir, true);
        String name = FilenameUtils.getBaseName(tiffPath) + "_tif";
        String newXmlRootPath = normalGeoServerDataDir + "/workspaces/" + workspace + "/" + name;
        String newCoverageStoreXmlPath = newXmlRootPath + "/coveragestore.xml";
        String newCoverageXmlPath = newXmlRootPath + "/" + name + "/coverage.xml";
        String newLayerXmlPath = newXmlRootPath + "/" + name + "/layer.xml";

        Map<String, Object> params = generateTiffParams(manager, geoServerDataDir, workspace, tiffPath, srs);
        String coverageStoreContent = mapTemplate(readTemplate(COVERAGESTORE_TEMPLATE_PATH), params);
        String coverageContent = mapTemplate(readTemplate(COVERAGE_TEMPLATE_PATH), params);
        String layerContent = mapTemplate(readTemplate(LAYER_TEMPLATE_PATH), params);

        FileUtils.writeStringToFile(new File(newCoverageStoreXmlPath), coverageStoreContent, DEFAULT_CHARSET);
        FileUtils.writeStringToFile(new File(newCoverageXmlPath), coverageContent, DEFAULT_CHARSET);
        FileUtils.writeStringToFile(new File(newLayerXmlPath), layerContent, DEFAULT_CHARSET);

        return name;
    }

    public Map<String, Object> generateShapeParams(GeoServerRESTManager manager,
                                                   String geoServerDataDir,
                                                   String workspace,
                                                   String shapePath,
                                                   String srs) throws IOException {

        shapePath = FilenameUtils.normalize(shapePath, true);
        String normalGeoServerDataDir = FilenameUtils.normalize(geoServerDataDir, true);
        String name = FilenameUtils.getBaseName(shapePath) + "_shp";

        String storeId = "DataStoreInfoImpl-" + randomId();

        if (!manager.getReader().existsWorkspace(workspace)) {
            manager.getPublisher().createWorkspace(workspace);
        }

        String workspaceId;
        try {
            String workspaceXmlPath = normalGeoServerDataDir + "/workspaces/" + workspace + "/workspace.xml";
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
            String namespaceXmlPath = normalGeoServerDataDir + "/workspaces/" + workspace + "/namespace.xml";
            String namespaceInfo = FileUtils.readFileToString(new File(namespaceXmlPath), DEFAULT_CHARSET);
            JSONObject namespaceJsonObject = XmlUtils.xml2Json(namespaceInfo);
            namespaceId = Objects.requireNonNull(namespaceJsonObject).getJSONObject("namespace").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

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
            styleId = Objects.requireNonNull(styleJsonObject).getJSONObject("style").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        String type = "VECTOR";

        Map<String, Object> params = new HashMap<>();
        params.put("storeId", storeId);
        params.put("storeName", name);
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


    public Map<String, Object> generateTiffParams(GeoServerRESTManager manager,
                                                  String geoServerDataDir,
                                                  String workspace,
                                                  String tiffPath,
                                                  String srs) throws IOException {

        tiffPath = FilenameUtils.normalize(tiffPath, true);
        String normalGeoServerDataDir = FilenameUtils.normalize(geoServerDataDir, true);
        String name = FilenameUtils.getBaseName(tiffPath) + "_tif";

        String storeId = "CoverageStoreInfoImpl-" + randomId();

        if (!manager.getReader().existsWorkspace(workspace)) {
            manager.getPublisher().createWorkspace(workspace);
        }

        String workspaceId;
        try {
            String workspaceXmlPath = normalGeoServerDataDir + "/workspaces/" + workspace + "/workspace.xml";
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
            String namespaceXmlPath = normalGeoServerDataDir + "/workspaces/" + workspace + "/namespace.xml";
            String namespaceInfo = FileUtils.readFileToString(new File(namespaceXmlPath), DEFAULT_CHARSET);
            JSONObject namespaceJsonObject = XmlUtils.xml2Json(namespaceInfo);
            namespaceId = Objects.requireNonNull(namespaceJsonObject).getJSONObject("namespace").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        CoordinateSystem coordinateSystem;
        try {
            coordinateSystem = CRS.decode(srs).getCoordinateSystem();
        } catch (FactoryException e) {
            e.printStackTrace();
            throw new IOException(srs + " is not supported");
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
            styleId = Objects.requireNonNull(styleJsonObject).getJSONObject("style").getString("id");
        } catch (JDOMException | NullPointerException e) {
            e.printStackTrace();
            throw new IOException("geoserver xml file wrong");
        }

        String type = "RASTER";

        Map<String, Object> params = new HashMap<>();
        params.put("storeId", storeId);
        params.put("storeName", name);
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

    private static String randomId() {
        return Long.toHexString(RandomUtils.nextLong(0x1000000L, 0xFFFFFFFFL))
                + ":"
                + Long.toHexString(RandomUtils.nextLong(0x10000000000L, 0xFFFFFFFFFFFL))
                + ":-"
                + Long.toHexString(RandomUtils.nextLong(0x1000L, 0xFFFFL));
    }

    public static String readTemplate(String templatePath) throws IOException {
        InputStream inputStream = GeoServerUtils.class.getClassLoader().getResourceAsStream(templatePath);
        return IOUtils.toString(Objects.requireNonNull(inputStream), "UTF-8");
    }

    public static String mapTemplate(String template, Map<String, Object> params) {
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            template = template.replace(String.format("${%s}", entry.getKey()), String.valueOf(entry.getValue()));
        }
        return template;
    }

}
