package com.orbita.geoserver.core.util;

import org.apache.commons.io.FileUtils;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.shapefile.files.ShpFiles;
import org.geotools.data.shapefile.shp.ShapefileReader;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiLineString;
import org.opengis.feature.simple.SimpleFeatureType;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.cs.CoordinateSystem;

import java.io.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class GeoFileUtils {

    public static final String DEFAULT_ENCODE = "UTF-8";
    public static final String EPSG_URL = "http://www.prj2epsg.org/search.json";

    public static String unzip(String zipPath, String outputPath) {
        try {
            File outputDir = new File(outputPath);
            outputDir.mkdirs();

            File sourceFile = new File(zipPath);
            ZipFile zipFile = new ZipFile(sourceFile);
            Enumeration<? extends ZipEntry> zipEntries = zipFile.entries();
            String insideFileName = null;
            while (zipEntries.hasMoreElements()) {
                ZipEntry zipEntry = zipEntries.nextElement();

                String entryName = zipEntry.getName();
                insideFileName = entryName.substring(0, entryName.lastIndexOf("."));
                String outputFilePath = outputPath + File.separator + entryName;

                InputStream inputStream = zipFile.getInputStream(zipEntry);
                OutputStream outputStream = new FileOutputStream(outputFilePath);

                byte[] buffer = new byte[2048];
                int len;
                while ((len = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, len);
                }
                inputStream.close();
                outputStream.close();
            }
            zipFile.close();
            return insideFileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Boolean removeDir(String dir) {
        File directory = new File(dir);
        if (directory.exists() && directory.isDirectory()) {
            try {
                FileUtils.deleteDirectory(directory);
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        }
        return true;
    }

    public static String readFile(String path) throws IOException {
        return readFile(path, DEFAULT_ENCODE);
    }

    public static String readFile(String path, String encode) throws IOException {
        return FileUtils.readFileToString(new File(path), encode);
    }

    public static Double[] readBBOXFromShapeFile(String shpPath) {
        File shpFile = new File(shpPath);
        if (shpFile.exists() && shpFile.isFile() && shpPath.endsWith(".shp")) {
            try {
                ShapefileDataStore dataStore = new ShapefileDataStore(shpFile.toURI().toURL());
                ReferencedEnvelope envelope = dataStore.getFeatureSource().getBounds();

                // 为避免当图形为一个点时 max == min 的情况，需要人为扩充BBOX大小
                double maxX = envelope.getMaxX() + 1;
                double maxY = envelope.getMaxY() + 1;
                double minX = envelope.getMinX() - 1;
                double minY = envelope.getMinY() - 1;
                return new Double[]{maxX, maxY, minX, minY};
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static Double[] readBBOXFromEpsg(String srs) {
        try {
            CoordinateSystem coordinateSystem = CRS.decode(srs).getCoordinateSystem();
            double maxX = coordinateSystem.getAxis(1).getMaximumValue();
            double maxY = coordinateSystem.getAxis(0).getMaximumValue();
            double minX = coordinateSystem.getAxis(1).getMinimumValue();
            double minY = coordinateSystem.getAxis(0).getMinimumValue();
            return new Double[]{maxX, maxY, minX, minY};
        } catch (FactoryException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String getWktFromShpFile(String shpPath) {
        try {
            File file = new File(shpPath);
            ShapefileDataStore dataStore = new ShapefileDataStore(file.toURI().toURL());
            SimpleFeatureType simpleFeatureType = dataStore.getSchema();
            CoordinateReferenceSystem crs = simpleFeatureType.getCoordinateReferenceSystem();
            return crs.toWKT();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public static String wktToEpsg(String wkt) {
        Map<String, String> params = new HashMap<>();
        params.put("mode", "wkt");
        params.put("terms", wkt);
        String result = HttpClientUtils.doGet(EPSG_URL, params);
        Map<String, ?> resultJsonMap = JsonUtils.readMap(result);
        List<Map<String, String>> codes = (List<Map<String, String>>) resultJsonMap.get("codes");
        return "EPSG:" + codes.get(0).get("code");
    }

    public static String getShpSRSFromShp(String shpPath) {
        return wktToEpsg(getWktFromShpFile(shpPath));
    }

    public static String getShpSRSFromPrj(String prjFilePath) {
        try {
            String wkt = readFile(prjFilePath);

            if (wkt.contains("AUTHORITY") && wkt.contains("EPSG")) {
                String epsg = wkt.substring(wkt.indexOf("AUTHORITY"));
                epsg = epsg
                        .substring(epsg.indexOf(",") + 1, epsg.indexOf("]"))
                        .replaceAll("\"", "")
                        .trim();
                int code = Integer.parseInt(epsg);
                return "EPSG:" + code;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static List<String> deepFindAllShpFiles(String root, List<String> excludes) {
        List<String> shps = new ArrayList<>();
        deepFindAllShpFiles(shps, new File(root), excludes);
        return shps;
    }

    private static void deepFindAllShpFiles(List<String> shps, File root, List<String> excludes) {
        if (root.isDirectory()) {
            for (String exclude : excludes) {
                if (root.getName().matches(exclude)) {
                    return;
                }
            }
            File[] files = root.listFiles();
            if (files != null && files.length > 0) {
                Arrays.stream(files).forEach(file -> {
                    deepFindAllShpFiles(shps, file, excludes);
                });
            }
        } else if (root.isFile() && root.getName().endsWith(".shp")) {
            shps.add(root.getAbsolutePath());
        }
    }


    public static void main(String[] args) throws IOException {
        ShpFiles shpFiles = new ShpFiles(new File("D:\\shp\\HCM1_20181101220012_0006_L1B_MSS_B15_CCD1.shp"));
        ShapefileReader shapefileReader = new ShapefileReader(shpFiles, false, true, new GeometryFactory());
        MultiLineString multiLineString = (MultiLineString) shapefileReader.nextRecord().shape();
        Coordinate[] coordinates = multiLineString.getCoordinates();
        List<Double[]> points = new ArrayList<>();
        for (Coordinate coordinate : coordinates) {
            Double[] point = new Double[] {coordinate.x, coordinate.y};
            points.add(point);
        }
        double area = calcArea(points);
        System.err.println(area);

//        String str = JsonUtils.toJson(multiLineString.getCoordinates());
//        System.err.println(str);
    }

    public static Double calcArea(List<Double[]> points) {
        points.add(points.get(0));
        double area = 0;
        if (points.size() > 2) {
            for (int i = 0; i < points.size() - 1; i++) {
                Double[] p1 = points.get(i);
                Double[] p2 = points.get(i + 1);
                area += rad(p2[0] - p1[0]) * (2 + Math.sin(rad(p1[1])) + Math.sin(rad(p2[1])));
            }
            area = area * 6378137.0 * 6378137.0 / (2.0 * 1000000);
        }
        return Math.abs(area);
    }

    private static Double rad(Double d) {
        return d * Math.PI / 180.0;
    }

}
