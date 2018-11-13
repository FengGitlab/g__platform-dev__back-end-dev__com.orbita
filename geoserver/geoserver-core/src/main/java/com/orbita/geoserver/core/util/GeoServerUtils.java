package com.orbita.geoserver.core.util;

import com.alibaba.fastjson.JSONObject;
import it.geosolutions.geoserver.rest.GeoServerRESTManager;
import it.geosolutions.geoserver.rest.GeoServerRESTPublisher;
import it.geosolutions.geoserver.rest.GeoServerRESTReader;
import it.geosolutions.geoserver.rest.decoder.*;
import it.geosolutions.geoserver.rest.encoder.GSLayerEncoder;
import it.geosolutions.geoserver.rest.encoder.GSLayerGroupEncoder23;
import it.geosolutions.geoserver.rest.encoder.GSResourceEncoder;
import it.geosolutions.geoserver.rest.encoder.feature.GSFeatureTypeEncoder;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.geotools.data.shapefile.files.ShpFiles;
import org.geotools.data.shapefile.shp.ShapefileReader;
import org.jdom2.JDOMException;
import org.junit.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiLineString;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class GeoServerUtils {

    public static final String DEFAULT_TIF_STYLE = "raster";
    public static final String DEFAULT_SHP_STYLE = "polygon";

    public static final String DEFAULT_EPSG = "EPSG:4326";


    public static GeoServerRESTManager getManager(String serverUrl, String username, String password) {
        try {
            return new GeoServerRESTManager(new URL(serverUrl), username, password);
        } catch (MalformedURLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public static GeoServerRESTPublisher getPublisher(String serverUrl, String username, String password) {
        return getManager(serverUrl, username, password).getPublisher();
    }

    public static GeoServerRESTReader getReader(String serverUrl, String username, String password) {
        return getManager(serverUrl, username, password).getReader();
    }

    public static Boolean createWorkspace(GeoServerRESTManager manager, String workspaceName) {
        if (manager.getReader().existsWorkspace(workspaceName)) {
            return true;
        } else {
            return manager.getPublisher().createWorkspace(workspaceName);
        }
    }

    @Test
    public void test( ) throws MalformedURLException {
        GeoServerRESTManager manager = getManager("http://cas.obtdata.com", "admin", "Orbita@2019");
//        GSAbstractStoreEncoder encoder = new GSShapefileDatastoreEncoder("test", new URL("file://home/mapserver/EngRS/geoserver/data/data/gaomi/wnfwzx.shp"));
//        manager.getStoreManager().create("gaomi", encoder);
        GSLayerEncoder gsLayerEncoder = new GSLayerEncoder();
        gsLayerEncoder.setDefaultStyle("wnfwzx_point");
        gsLayerEncoder.setEnabled(true);

        GSFeatureTypeEncoder featureTypeEncoder = new GSFeatureTypeEncoder();
        featureTypeEncoder.setName("gaomi_test");
        featureTypeEncoder.setNativeName("gaomi_test");
        featureTypeEncoder.setTitle("gaomi_test");
        featureTypeEncoder.setSRS("EPSG:4528");
        featureTypeEncoder.setNativeBoundingBox(4.0453148742E7, 4.0494486406E7, 4010833.339, 4054747.541, "EPSG:4528");
        featureTypeEncoder.setLatLonBoundingBox(-180, -90, 180, 90, "EPSG:4326");
        featureTypeEncoder.setProjectionPolicy(GSResourceEncoder.ProjectionPolicy.FORCE_DECLARED);
        featureTypeEncoder.setEnabled(true);
        featureTypeEncoder.setDescription("desc");
        featureTypeEncoder.setAbstract("abs");
        featureTypeEncoder.addKeyword("features");
        featureTypeEncoder.addKeyword("gaomi_test");

       boolean result =  manager.getPublisher().publishDBLayer("gaomi", "test", featureTypeEncoder, gsLayerEncoder);
        System.err.println(result);
    }

    public static void removeLayer(
            GeoServerRESTManager manager,
            String workspace,
            String layerName) {

        manager.getPublisher().removeLayer(workspace, layerName);
        manager.getPublisher().removeCoverageStore(workspace, layerName, true);
        manager.getPublisher().removeDatastore(workspace, layerName, true);
    }

    public static Boolean publishShp(
            GeoServerRESTManager manager,
            String workspace,
            String zipPath) {

        return publishShp(manager, workspace, zipPath, null, DEFAULT_SHP_STYLE);
    }

    public static Boolean publishShp(
            GeoServerRESTManager manager,
            String workspace,
            String zipPath,
            String srs,
            String style) {

        String outputPath = zipPath.substring(0, zipPath.lastIndexOf("."));
        String insideFileName = GeoFileUtils.unzip(zipPath, outputPath);

        if (EmptyUtils.isEmpty(srs)) {
            srs = GeoFileUtils.getShpSRSFromPrj(outputPath + File.separator + insideFileName + ".prj");
        }
        if (EmptyUtils.isEmpty(srs)) {
            srs = GeoFileUtils.getShpSRSFromShp(outputPath + File.separator + insideFileName + ".shp");
        }
        if (EmptyUtils.isEmpty(srs)) {
            srs = DEFAULT_EPSG;
        }

        GeoFileUtils.removeDir(outputPath);

        if (EmptyUtils.isEmpty(insideFileName) || manager.getReader().existsLayer(workspace, insideFileName)) {
            return false;
        }

        File zipFile = new File(zipPath);
        if (!zipFile.exists() || !zipFile.isFile()) {
            return false;
        }

        try {
            createWorkspace(manager, workspace);
            return manager.getPublisher().publishShp(workspace, insideFileName, insideFileName, zipFile, srs, style);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Boolean publishTif(GeoServerRESTManager manager, String workspace, String filePath) {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            return false;
        }

        if (manager.getReader().existsLayer(workspace, file.getName().split("\\.")[0])) {
            return false;
        }

        String layerName = file.getName().split("\\.")[0];

        try {
            return manager
                    .getPublisher()
                    .publishGeoTIFF(workspace, layerName, file);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Boolean publishTif(
            GeoServerRESTManager manager,
            String workspace,
            String filePath,
            String srs,
            String style) {

        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            return false;
        }

        if (manager.getReader().existsLayer(workspace, file.getName().split("\\.")[0])) {
            return false;
        }

        String layerName = file.getName().split("\\.")[0];

        try {
            createWorkspace(manager, workspace);
            return manager
                    .getPublisher()
                    .publishGeoTIFF(
                            workspace,
                            layerName,
                            layerName,
                            file,
                            srs,
                            GSResourceEncoder.ProjectionPolicy.FORCE_DECLARED,
                            style,
                            null);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Double[] getLayerCenter(
            GeoServerRESTManager manager,
            String workspace,
            String layerName) {

        RESTLayer layer = manager.getReader().getLayer(workspace, layerName);
        RESTResource resource = manager.getReader().getResource(layer);
        return new Double[]{(resource.getMaxX() + resource.getMinX()) / 2, (resource.getMaxY() + resource.getMinY()) / 2};
    }

    public static Integer[] readTifCenter(String tifPath) {
        try {
            BufferedImage image = ImageIO.read(new FileInputStream(new File(tifPath)));
            int width = image.getWidth();
            int height = image.getHeight();
            return new Integer[]{width / 2, height / 2};
        } catch (IOException e) {
            return new Integer[]{0, 0};
        }
    }

    public static Integer[] readTifWidthAndHeight(String tifPath) {
        try {
            BufferedImage image = ImageIO.read(new FileInputStream(new File(tifPath)));
            int width = image.getWidth();
            int height = image.getHeight();
            return new Integer[]{width, height};
        } catch (IOException e) {
            return new Integer[]{0, 0};
        }
    }

    public static List<Double[]> getShpCoorsClockwise(String shpPath) throws IOException {
        ShpFiles shpFiles = new ShpFiles(new File(shpPath).toURI().toURL());
        ShapefileReader shapefileReader = new ShapefileReader(shpFiles, false, true, new GeometryFactory());
        MultiLineString multiLineString = (MultiLineString) shapefileReader.nextRecord().shape();

        List<Double[]> coors = new ArrayList<>();
        for (Coordinate coordinate : multiLineString.getCoordinates()) {
            coors.add(new Double[]{coordinate.x, coordinate.y});
        }
        coors.remove(coors.size() - 1);

        if (coors.size() != 4) {
            throw new IOException("shape is not square");
        }
        return coors;
    }

    public static Double[] readTfwCenter(String tifPath) {
        try {
            BufferedImage image = ImageIO.read(new FileInputStream(new File(tifPath)));
            int width = image.getWidth();
            int height = image.getHeight();
            int x = width / 2;
            int y = height / 2;

            String tfwPath = FilenameUtils.removeExtension(tifPath) + ".tfw";

            List<Double> lines = FileUtils.readLines(new File(tfwPath), "UTF-8")
                    .stream().map(Double::parseDouble).collect(Collectors.toList());

            lines.forEach(System.err::println);

            double lng = lines.get(0) * x + lines.get(2) * y + lines.get(4);
            double lat = lines.get(1) * x + lines.get(3) * y + lines.get(5);
            return new Double[]{lng, lat};

        } catch (IOException e) {
            e.printStackTrace();
            return new Double[]{0.0, 0.0};
        }

    }

    public static String getLayerSRS(
            GeoServerRESTManager manager,
            String workspace,
            String layerName) {

        RESTLayer layer = manager.getReader().getLayer(workspace, layerName);
        RESTResource resource = manager.getReader().getResource(layer);
        return resource.getCRS();
    }

    public static Boolean setLayerGroup(GeoServerRESTManager manager, String workspace, String layerGroup, List<String> layers) {
        GSLayerGroupEncoder23 layerGroupEncoder = new GSLayerGroupEncoder23();
        layers.forEach(layerGroupEncoder::addLayer);
        if (manager.getReader().existsLayerGroup(workspace, layerGroup)) {
            return manager.getPublisher().configureLayerGroup(workspace, layerGroup, layerGroupEncoder);
        } else if (EmptyUtils.isNotEmpty(layers)) {
            return manager.getPublisher().createLayerGroup(workspace, layerGroup, layerGroupEncoder);
        } else {
            return false;
        }
    }

    public static Boolean addToLayerGroup(GeoServerRESTManager manager, String workspace, String layerGroup, List<String> layers) {
        Set<String> allLayers = new LinkedHashSet<>();

        if (manager.getReader().existsLayerGroup(workspace, layerGroup)) {
            RESTLayerGroup restLayerGroup = manager.getReader().getLayerGroup(workspace, layerGroup);
            RESTPublishedList restPublishedList = restLayerGroup.getPublishedList();
            if (restPublishedList != null) {
                for (RESTPublished restPublished : restPublishedList) {
                    String layerName = restPublished.getName().substring(restPublished.getName().indexOf(":"));
                    allLayers.add(layerName);
                }
            }
        }

        allLayers.addAll(layers);

        return setLayerGroup(manager, workspace, layerGroup, new ArrayList<>(allLayers));
    }

    public static Boolean removeLayerGroup(GeoServerRESTManager manager, String layerGroupName) {
        return manager.getPublisher().removeLayerGroup(layerGroupName);
    }

    public static String createShpLocalXml(String workspace,
                                           String shpFilePath,
                                           String geoserverDataDir,
                                           String dataStoreTemplate,
                                           String featureTypeTemplate,
                                           String layerTemplate,
                                           Boolean isOverwrite,
                                           String srs) {
        return createShpLocalXml(
                workspace,
                shpFilePath,
                geoserverDataDir,
                dataStoreTemplate,
                featureTypeTemplate,
                layerTemplate,
                isOverwrite, srs, null);
    }

    public static String createShpLocalXml(
            String workspace,
            String shpFilePath,
            String geoserverDataDir,
            String dataStoreTemplate,
            String featureTypeTemplate,
            String layerTemplate,
            Boolean isOverwrite,
            String srs,
            String style) {

        try {
            shpFilePath = FilenameUtils.separatorsToUnix(shpFilePath);
            File shpFile = new File(shpFilePath);
            if (!shpFile.exists() || !shpFile.isFile()) {
                throw new FileNotFoundException("shp file not exists");
            }

            String name = FilenameUtils.getBaseName(shpFilePath) + "_shp_" + Long.toHexString(RandomUtils.nextLong(0x1000L, 0xFFFFL));
            String newImagePath = geoserverDataDir
                    + File.separator
                    + "workspaces"
                    + File.separator
                    + workspace
                    + File.separator
                    + name;
            File newImageDir = new File(newImagePath);
            if (newImageDir.exists()) {
                if (isOverwrite) {
                    FileUtils.deleteDirectory(newImageDir);
                } else {
                    return name;
                }
            }

            Double[] bbox = GeoFileUtils.readBBOXFromEpsg(srs);

            String workspaceXmlPath = geoserverDataDir
                    + File.separator
                    + "workspaces"
                    + File.separator
                    + workspace
                    + File.separator
                    + "workspace.xml";
            String workspaceInfo = FileUtils.readFileToString(new File(workspaceXmlPath), GeoFileUtils.DEFAULT_ENCODE);
            JSONObject workspaceJsonObject = XmlUtils.xml2Json(workspaceInfo);
            String workspaceId = Objects.requireNonNull(workspaceJsonObject).getJSONObject("workspace").getString("id");

            String namespaceXmlPath = geoserverDataDir
                    + File.separator
                    + "workspaces"
                    + File.separator
                    + workspace
                    + File.separator
                    + "namespace.xml";
            String namespaceInfo = FileUtils.readFileToString(new File(namespaceXmlPath), GeoFileUtils.DEFAULT_ENCODE);
            JSONObject namespaceJsonObject = XmlUtils.xml2Json(namespaceInfo);
            String namespaceId = Objects.requireNonNull(namespaceJsonObject).getJSONObject("namespace").getString("id");
            String namespace = Objects.requireNonNull(namespaceJsonObject).getJSONObject("namespace").getString("uri");

            String polygonStyleXmlPath = geoserverDataDir
                    + File.separator
                    + "styles"
                    + File.separator
                    + "polygon.xml";
            if (!StringUtils.isEmpty(style)) {
                polygonStyleXmlPath = geoserverDataDir
                        + File.separator
                        + "styles"
                        + File.separator
                        + style
                        + ".xml";
            }
            String polygonStyleInfo = FileUtils.readFileToString(new File(polygonStyleXmlPath), GeoFileUtils.DEFAULT_ENCODE);
            JSONObject polygonStyleJsonObject = XmlUtils.xml2Json(polygonStyleInfo);
            String polygonStyleId = Objects.requireNonNull(polygonStyleJsonObject).getJSONObject("style").getString("id");

            String dataStoreId = "DataStoreInfoImpl-" + randomId();
            String featureTypeId = "FeatureTypeInfoImpl-" + randomId();
            String layerId = "LayerInfoImpl-" + randomId();

            Map<String, String> params = new HashMap<>();
            params.put("dataStoreId", dataStoreId);
            params.put("dataStoreName", name);
            params.put("workspaceId", workspaceId);
            params.put("namespace", namespace);
            params.put("shpDir", shpFilePath);

            params.put("resourceClass", "featureType");
            params.put("resourceId", featureTypeId);
            params.put("name", name);
            params.put("nativeName", FilenameUtils.getBaseName(shpFilePath));
            params.put("namespaceId", namespaceId);
            params.put("srs", srs);
            params.put("maxX", Objects.requireNonNull(bbox)[0].toString());
            params.put("maxY", Objects.requireNonNull(bbox)[1].toString());
            params.put("minX", Objects.requireNonNull(bbox)[2].toString());
            params.put("minY", Objects.requireNonNull(bbox)[3].toString());

            params.put("layerId", layerId);
            params.put("styleId", polygonStyleId);
            params.put("type", "VECTOR");

            params.forEach((k, v) -> {
                if (EmptyUtils.isEmpty(v)) {
                    throw new NullPointerException();
                }
            });

            dataStoreTemplate = generateTemplate(dataStoreTemplate, params);
            featureTypeTemplate = generateTemplate(featureTypeTemplate, params);
            layerTemplate = generateTemplate(layerTemplate, params);

            String newDataStoreXmlPath = newImagePath + File.separator + "datastore.xml";
            String newFeatureTypeXmlPath = newImagePath + File.separator + name + File.separator + "featuretype.xml";
            String newLayerXmlPath = newImagePath + File.separator + name + File.separator + "layer.xml";

            File newDataStoreXml = new File(newDataStoreXmlPath);
            newDataStoreXml.getParentFile().mkdirs();
            newDataStoreXml.createNewFile();
            FileUtils.writeStringToFile(newDataStoreXml, dataStoreTemplate, GeoFileUtils.DEFAULT_ENCODE);

            File newFeatureTypeXml = new File(newFeatureTypeXmlPath);
            newFeatureTypeXml.getParentFile().mkdirs();
            newFeatureTypeXml.createNewFile();
            FileUtils.writeStringToFile(newFeatureTypeXml, featureTypeTemplate, GeoFileUtils.DEFAULT_ENCODE);

            File newLayerXml = new File(newLayerXmlPath);
            newLayerXml.getParentFile().mkdirs();
            newLayerXml.createNewFile();
            FileUtils.writeStringToFile(newLayerXml, layerTemplate, GeoFileUtils.DEFAULT_ENCODE);

            return name;
        } catch (IOException | JDOMException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String createTifLocalXml(
            String workspace,
            String tifFilePath,
            String geoserverDataDir,
            String coveragestoreTemplate,
            String coverageTemplate,
            String layerTemplate,
            Boolean isOverwrite,
            String srs,
            String style) {

        try {

            geoserverDataDir = FilenameUtils.normalize(geoserverDataDir, true);
            tifFilePath = FilenameUtils.normalize(tifFilePath, true);

            File tifFile = new File(tifFilePath);
            if (!tifFile.exists() || !tifFile.isFile()) {
                throw new FileNotFoundException("tif file not exists");
            }
            if (!FilenameUtils.directoryContains(geoserverDataDir, tifFilePath)) {
                throw new FileNotFoundException("tif file not in geoserver data_dir");
            }

            tifFilePath = FilenameUtils.normalize(
                    FilenameUtils
                            .normalize(tifFilePath)
                            .replace(
                                    FilenameUtils.normalize(geoserverDataDir) + File.separator,
                                    ""),
                    true);
            String name = FilenameUtils.getBaseName(tifFilePath) + "_tif_" + Long.toHexString(RandomUtils.nextLong(0x1000L, 0xFFFFL));

            String newImagePath = geoserverDataDir
                    + File.separator
                    + "workspaces"
                    + File.separator
                    + workspace
                    + File.separator
                    + name;
            File newImageDir = new File(newImagePath);
            if (newImageDir.exists()) {
                if (isOverwrite) {
                    FileUtils.deleteDirectory(newImageDir);
                } else {
                    return name;
                }
            }

            Double[] bbox = GeoFileUtils.readBBOXFromEpsg(srs);

            String workspaceXmlPath = geoserverDataDir
                    + File.separator
                    + "workspaces"
                    + File.separator
                    + workspace
                    + File.separator
                    + "workspace.xml";
            String workspaceInfo = FileUtils.readFileToString(new File(workspaceXmlPath), GeoFileUtils.DEFAULT_ENCODE);
            JSONObject workspaceJsonObject = XmlUtils.xml2Json(workspaceInfo);
            String workspaceId = Objects.requireNonNull(workspaceJsonObject).getJSONObject("workspace").getString("id");

            String namespaceXmlPath = geoserverDataDir
                    + File.separator
                    + "workspaces"
                    + File.separator
                    + workspace
                    + File.separator
                    + "namespace.xml";
            String namespaceInfo = FileUtils.readFileToString(new File(namespaceXmlPath), GeoFileUtils.DEFAULT_ENCODE);
            JSONObject namespaceJsonObject = XmlUtils.xml2Json(namespaceInfo);
            String namespaceId = Objects.requireNonNull(namespaceJsonObject).getJSONObject("namespace").getString("id");

            String rasterStyleXmlPath = geoserverDataDir
                    + File.separator
                    + "styles"
                    + File.separator
                    + "raster.xml";
            if (!StringUtils.isEmpty(style)) {
                rasterStyleXmlPath = geoserverDataDir
                        + File.separator
                        + "styles"
                        + File.separator
                        + style
                        + ".xml";
            }
            String rasterStyleInfo = FileUtils.readFileToString(new File(rasterStyleXmlPath), GeoFileUtils.DEFAULT_ENCODE);
            JSONObject rasterStyleJsonObject = XmlUtils.xml2Json(rasterStyleInfo);
            String rasterStyleId = Objects.requireNonNull(rasterStyleJsonObject).getJSONObject("style").getString("id");

            String coverageStoreId = "CoverageStoreInfoImpl-" + randomId();
            String coverageId = "CoverageInfoImpl-" + randomId();
            String layerId = "LayerInfoImpl-" + randomId();

            Map<String, String> params = new HashMap<>();
            params.put("coverageStoreId", coverageStoreId);
            params.put("coverageStoreName", name);
            params.put("workspaceId", workspaceId);
            params.put("tifDir", tifFilePath);

            params.put("resourceClass", "coverage");
            params.put("resourceId", coverageId);
            params.put("name", name);
            params.put("namespaceId", namespaceId);
            params.put("srs", srs);
            params.put("maxX", Objects.requireNonNull(bbox)[0].toString());
            params.put("maxY", Objects.requireNonNull(bbox)[1].toString());
            params.put("minX", Objects.requireNonNull(bbox)[2].toString());
            params.put("minY", Objects.requireNonNull(bbox)[3].toString());

            params.put("layerId", layerId);
            params.put("styleId", rasterStyleId);
            params.put("type", "RASTER");

            params.forEach((k, v) -> {
                if (EmptyUtils.isEmpty(v)) {
                    throw new NullPointerException();
                }
            });

            coveragestoreTemplate = generateTemplate(coveragestoreTemplate, params);
            coverageTemplate = generateTemplate(coverageTemplate, params);
            layerTemplate = generateTemplate(layerTemplate, params);

            String newCoverageStoreXmlPath = newImagePath + File.separator + "coveragestore.xml";
            String newCoverageXmlPath = newImagePath + File.separator + name + File.separator + "coverage.xml";
            String newLayerXmlPath = newImagePath + File.separator + name + File.separator + "layer.xml";

            File newCoverageStoreXml = new File(newCoverageStoreXmlPath);
            newCoverageStoreXml.getParentFile().mkdirs();
            newCoverageStoreXml.createNewFile();
            FileUtils.writeStringToFile(newCoverageStoreXml, coveragestoreTemplate, GeoFileUtils.DEFAULT_ENCODE);

            File newCoverageXml = new File(newCoverageXmlPath);
            newCoverageXml.getParentFile().mkdirs();
            newCoverageXml.createNewFile();
            FileUtils.writeStringToFile(newCoverageXml, coverageTemplate, GeoFileUtils.DEFAULT_ENCODE);

            File newLayerXml = new File(newLayerXmlPath);
            newLayerXml.getParentFile().mkdirs();
            newLayerXml.createNewFile();
            FileUtils.writeStringToFile(newLayerXml, layerTemplate, GeoFileUtils.DEFAULT_ENCODE);

            return name;
        } catch (IOException | JDOMException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String createTifLocalXml(
            String workspace,
            String tifFilePath,
            String geoserverDataDir,
            String coveragestoreTemplate,
            String coverageTemplate,
            String layerTemplate,
            Boolean isOverwrite,
            String srs) {

        return createTifLocalXml(
                workspace,
                tifFilePath,
                geoserverDataDir,
                coveragestoreTemplate,
                coverageTemplate,
                layerTemplate,
                isOverwrite,
                srs,
                null);
    }

    private static String randomId() {
        return Long.toHexString(RandomUtils.nextLong(0x1000000L, 0xFFFFFFFFL))
                + ":"
                + Long.toHexString(RandomUtils.nextLong(0x10000000000L, 0xFFFFFFFFFFFL))
                + ":-"
                + Long.toHexString(RandomUtils.nextLong(0x1000L, 0xFFFFL));
    }

    private static String generateTemplate(String template, Map<String, String> params) throws IOException {
        for (Map.Entry<String, String> entry : params.entrySet()) {
            template = template.replace("${" + entry.getKey() + "}", entry.getValue());
        }
        return template;
    }

}
