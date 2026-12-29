package com.orbita.geoserver.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.geoserver.core.calibrate.CalibrateParam;
import com.orbita.geoserver.core.calibrate.Calibrater;
import com.orbita.geoserver.core.calibrate.SpatialReference;
import com.orbita.geoserver.core.service.CalibrateService;
import com.orbita.geoserver.core.util.EmptyUtils;
import com.orbita.geoserver.core.util.GeoFileUtils;
import com.orbita.geoserver.core.util.GeoServerUtils;
import it.geosolutions.geoserver.rest.GeoServerRESTManager;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Component
public class CalibrateServiceImpl implements CalibrateService {

    private static final String DEFAULT_SHAPE_STYLE = "raster";
    private static final String CALIBRATE_SHAPE_STYLE = "red_shp";
    private static final String DEFAULT_SRS = "EPSG:4326";
    private static final String DATASTORE_TEMPLATE_PATH = "geoserver-template/datastore.xml";
    private static final String FEATURETYPE_TEMPLATE_PATH = "geoserver-template/featuretype.xml";
    private static final String LAYER_TEMPLATE_PATH = "geoserver-template/layer.xml";
    private static final String COVERAGESTORE_TEMPLATE_PATH = "geoserver-template/coveragestore.xml";
    private static final String COVERAGE_TEMPLATE_PATH = "geoserver-template/coverage.xml";

    @Value("${calibrate.geoserver.style.shape}")
    private String shapeStyle;

    @Value("${rpc.geoserver.url}")
    private String rpcGeoServerUrl;

    @Value("${geoserver_usr}")
    private String rpcGeoServerUsr;

    @Value("${geoserver_pwd}")
    private String rpcGeoServerPwd;

    @Value("${rpc.geoserver.data-dir}")
    private String geoServerDataDir;

    private GeoServerRESTManager manager;

    private GeoServerRESTManager getManager() {
        if (manager == null) {
            try {
                manager = new GeoServerRESTManager(new URL(rpcGeoServerUrl), rpcGeoServerUsr, rpcGeoServerPwd);
            } catch (MalformedURLException e) {
                e.printStackTrace();
            }
        }
        return manager;
    }

    @Scheduled(cron = "${geoserver.clear-temp.cron}")
    public void clearAllTemps() {
        removeWorkspace(TEMP_WORKSPACE);
    }

    public void removeWorkspace(String workspace) {
        getManager().getPublisher().removeWorkspace(workspace, true);
    }

    public Boolean createWorkspace(String workspace) {
        return GeoServerUtils.createWorkspace(
                getManager(),
                workspace);
    }

    @Override
    public Map<String, String> publishTemp(String tifPath, String shpPath, Boolean generateTfw, Boolean useDefaultTfw)
            throws IOException {

        if (!new File(tifPath).canExecute() || !new File(shpPath).canExecute()) {
            throw new IOException("file can not be excuted");
        }

        if (generateTfw) {
            if (useDefaultTfw) {
                String defaultTfw = "0.01\n" +
                        "0.0000000000\n" +
                        "0.0000000000\n" +
                        "-0.01\n" +
                        "0.005\n" +
                        "-0.005\n";
                writeTfw(tifPath, defaultTfw);
            } else {
                SpatialReference spatialReference = calcSpatialReferenceByShp(tifPath, shpPath);
                writeTfw(tifPath, spatialReference);
            }
        }

        createWorkspace(TEMP_WORKSPACE);
        String tifName = publishLocalTif(TEMP_WORKSPACE, tifPath);
        if (StringUtils.isEmpty(tifName)) {
            throw new IOException("publish local tif failed");
        }
        String shpName = publishLocalShp(TEMP_WORKSPACE, shpPath);
        if (StringUtils.isEmpty(shpName)) {
            throw new IOException("publish local shp failed");
        }

        getManager().getPublisher().reload();
        Map<String, String> layerMap = new HashMap<>();
        layerMap.put("shp", shpName);
        layerMap.put("tif", tifName);

        return layerMap;
    }

    public SpatialReference calcSpatialReferenceByShp(String tifPath, String shpPath) throws IOException {
        Integer[] widthAndHeight = GeoServerUtils.readTifWidthAndHeight(tifPath);
        List<Double[]> coorsClockwise = GeoServerUtils.getShpCoorsClockwise(shpPath);

        CalibrateParam calibrateParam1 = new CalibrateParam();
        calibrateParam1.setLongitude(coorsClockwise.get(0)[0]);
        calibrateParam1.setLatigude(coorsClockwise.get(0)[1]);
        calibrateParam1.setXPixel(0.0);
        calibrateParam1.setYPixel(0.0);
        calibrateParam1.setElevation(0.0);

        CalibrateParam calibrateParam2 = new CalibrateParam();
        calibrateParam2.setLongitude(coorsClockwise.get(1)[0]);
        calibrateParam2.setLatigude(coorsClockwise.get(1)[1]);
        calibrateParam2.setXPixel(Double.valueOf(widthAndHeight[0]));
        calibrateParam2.setYPixel(0.0);
        calibrateParam2.setElevation(0.0);

        CalibrateParam calibrateParam3 = new CalibrateParam();
        calibrateParam3.setLongitude(coorsClockwise.get(2)[0]);
        calibrateParam3.setLatigude(coorsClockwise.get(2)[1]);
        calibrateParam3.setXPixel(Double.valueOf(widthAndHeight[0]));
        calibrateParam3.setYPixel(Double.valueOf(widthAndHeight[1]));
        calibrateParam3.setElevation(0.0);

        CalibrateParam calibrateParam4 = new CalibrateParam();
        calibrateParam4.setLongitude(coorsClockwise.get(3)[0]);
        calibrateParam4.setLatigude(coorsClockwise.get(3)[1]);
        calibrateParam4.setXPixel(0.0);
        calibrateParam4.setYPixel(Double.valueOf(widthAndHeight[1]));
        calibrateParam4.setElevation(0.0);

        List<CalibrateParam> calibrateParams = new ArrayList<>();
        calibrateParams.add(calibrateParam1);
        calibrateParams.add(calibrateParam2);
        calibrateParams.add(calibrateParam3);
        calibrateParams.add(calibrateParam4);

        return Calibrater.calcSpatialReference(calibrateParams);
    }

    @Override
    public Double[] coorsToPixel(String tifPath, String shpPath, Double longitude, Double latitude) throws IOException {
        SpatialReference spatialReference = calcSpatialReferenceByShp(tifPath, shpPath);
        return Calibrater.getPixelFromCoors(spatialReference, longitude, latitude);
    }

    @Override
    public Integer[] readTifCenter(String tifPath) {
        return GeoServerUtils.readTifCenter(tifPath);
    }

    @Override
    public Double[] readTfwCenter(String tifPath) {
        return GeoServerUtils.readTfwCenter(tifPath);
    }

    private String publishLocalTif(String workspace, String path) throws IOException {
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
                geoServerDataDir,
                coveragestoreTemplate,
                coverageTemplate,
                layerTemplate,
                true,
                srs);
    }

    private String publishLocalShp(String workspace, String path) throws IOException {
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

        String style = CALIBRATE_SHAPE_STYLE;

        if (!getManager().getReader().existsStyle(CALIBRATE_SHAPE_STYLE)) {
            style = DEFAULT_SHAPE_STYLE;
        }

        return GeoServerUtils.createShpLocalXml(
                workspace,
                path,
                geoServerDataDir,
                dataStoreTemplate,
                featureTypeTemplate,
                layerTemplate,
                true,
                srs,
                style);
    }

    private String readTemplate(String path) throws IOException {
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(path);
        return IOUtils.toString(inputStream, "UTF-8");
    }

    @Override
    public void writeTfw(String tifPath, String content) throws IOException {
        File tifFile = new File(tifPath);
        if (!tifFile.exists() || !tifFile.isFile()) {
            throw new FileNotFoundException("tif file not found: " + tifPath);
        }
        String tifName = tifFile.getName();
        String tfwName = tifName.substring(0, tifName.lastIndexOf(".")) + ".tfw";
        File tfwFile = new File(tifFile.getParent() + File.separator + tfwName);
        FileUtils.writeStringToFile(
                tfwFile,
                content,
                "UTF-8");
    }

    @Override
    public void writeTfw(String tifPath, List<CalibrateParam> calibrateParams)
            throws NegativeArraySizeException, IOException {
        SpatialReference spatialReference = Calibrater.calcSpatialReference(calibrateParams);

        writeTfw(tifPath, spatialReference);
    }

    @Override
    public void writeTfw(String tifPath, SpatialReference spatialReference)
            throws NegativeArraySizeException, IOException {
        StringBuilder tfwContentBuilder = new StringBuilder();
        for (double param : spatialReference.getParams()) {
            tfwContentBuilder.append(new BigDecimal(param).setScale(8, BigDecimal.ROUND_HALF_UP).toPlainString()).append("\n");
        }
        writeTfw(tifPath, tfwContentBuilder.toString());
    }

    @Override
    public Double[] getRoughCenterFromShp(String tifPath) throws IOException {
        File tifFile = new File(tifPath);
        if (!tifFile.exists() || !tifFile.isFile()) {
            throw new FileNotFoundException("tif file not found: " + tifPath);
        }

        String shpPath = tifPath.substring(0, tifPath.lastIndexOf(".")) + ".shp";
        File shpFile = new File(shpPath);
        if (!shpFile.exists() || !shpFile.isFile()) {
            return new Double[]{0.0, 0.0};
        }

        ShapefileDataStore shapefileDataStore = new ShapefileDataStore(new File(shpPath).toURI().toURL());
        ReferencedEnvelope envelope = shapefileDataStore.getFeatureSource().getBounds();

        double maxX = envelope.getMaxX();
        double maxY = envelope.getMaxY();
        double minX = envelope.getMinX();
        double minY = envelope.getMinY();

        double centerX = (maxX + minX) / 2;
        double centerY = (maxY + minY) / 2;

        return new Double[]{centerX, centerY};
    }

}
