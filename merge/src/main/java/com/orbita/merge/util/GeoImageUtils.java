package com.orbita.merge.util;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.geotools.data.shapefile.files.ShpFiles;
import org.geotools.data.shapefile.shp.ShapefileReader;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiLineString;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class GeoImageUtils {

    public static final Integer TRUE_COLOR = 1;
    public static final Integer FALSE_COLOR = 2;

    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

    public static void loadTif(String root, Integer type) throws IOException {
        FileUtils.iterateFiles(new File(root), new String[]{"shp"}, true).forEachRemaining(shape -> {
            List<String> imagePaths = new ArrayList<>();
            File parent = shape.getParentFile();
            List<File> filesInParent = Arrays.asList(Objects.requireNonNull(parent.listFiles()));
            String outputPath;
            if (Objects.equals(type, TRUE_COLOR)) {
                imagePaths.add(filesInParent.stream().filter(image -> image.getPath().contains("B02")).findFirst().get().getAbsolutePath());
                imagePaths.add(filesInParent.stream().filter(image -> image.getPath().contains("B07")).findFirst().get().getAbsolutePath());
                imagePaths.add(filesInParent.stream().filter(image -> image.getPath().contains("B14")).findFirst().get().getAbsolutePath());
                outputPath = parent.getAbsolutePath() + File.separator + "z_output.tif";
            } else if (Objects.equals(type, FALSE_COLOR)) {
                imagePaths.add(filesInParent.stream().filter(image -> image.getPath().contains("B07")).findFirst().get().getAbsolutePath());
                imagePaths.add(filesInParent.stream().filter(image -> image.getPath().contains("B14")).findFirst().get().getAbsolutePath());
                imagePaths.add(filesInParent.stream().filter(image -> image.getPath().contains("B28")).findFirst().get().getAbsolutePath());
                outputPath = parent.getAbsolutePath() + File.separator + "j_output.tif";
            } else {
                return;
            }

            List<Mat> mats = new ArrayList<>();
            imagePaths.forEach(imagePath -> mats.add(Imgcodecs.imread(imagePath, -1)));
            Mat mat = Imgcodecs.imread(outputPath, -1);
            Core.merge(mats, mat);
            Imgcodecs.imwrite(outputPath, mat);

            try {
                SpatialReference spatialReference = calcSpatialReferenceByShp(outputPath, shape.getAbsolutePath());
                String tfwPath = FilenameUtils.removeExtension(outputPath) + ".tfw";
                String builder = spatialReference.getXReso() + "\r\n" +
                        spatialReference.getXRotate() + "\r\n" +
                        spatialReference.getYRotate() + "\r\n" +
                        spatialReference.getYReso() + "\r\n" +
                        spatialReference.getXPixel() + "\r\n" +
                        spatialReference.getYPixel() + "\r\n";
                FileUtils.writeStringToFile(new File(tfwPath), builder, "UTF-8");
            } catch (IOException e) {
                e.printStackTrace();
            }

        });


    }

    public static Integer[] readTifWidthAndHeight(String tifPath) {
        Mat mat = Imgcodecs.imread(tifPath);
        return new Integer[]{mat.width(), mat.height()};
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

    public static SpatialReference calcSpatialReferenceByShp(String tifPath, String shpPath) throws IOException {
        Integer[] widthAndHeight = readTifWidthAndHeight(tifPath);

        List<Double[]> coorsClockwise = getShpCoorsClockwise(shpPath);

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

        return calcSpatialReference(calibrateParams);
    }

    public static SpatialReference calcSpatialReference(List<CalibrateParam> calibrateParams) {
        if (calibrateParams == null || calibrateParams.size() < 3) {
            throw new NegativeArraySizeException("the number of params should be more than 2");
        }

        BigDecimal xReso = BigDecimal.valueOf(-1);
        BigDecimal xRotate = BigDecimal.valueOf(-1);
        BigDecimal yRotate = BigDecimal.valueOf(-1);
        BigDecimal yReso = BigDecimal.valueOf(-1);
        BigDecimal xPixel = BigDecimal.valueOf(-1);
        BigDecimal yPixel = BigDecimal.valueOf(-1);

        for (int i = 0; i < calibrateParams.size() - 2; i++) {
            for (int j = i + 1; j < calibrateParams.size() - 1; j++) {
                for (int k = j + 1; k < calibrateParams.size(); k++) {
                    CalibrateParam param_1 = calibrateParams.get(i);
                    CalibrateParam param_2 = calibrateParams.get(j);
                    CalibrateParam param_3 = calibrateParams.get(k);

                    BigDecimal lngDiff_1 = BigDecimal.valueOf(param_2.getLongitude()).subtract(BigDecimal.valueOf(param_1.getLongitude()));
                    BigDecimal lngDiff_2 = BigDecimal.valueOf(param_3.getLongitude()).subtract(BigDecimal.valueOf(param_2.getLongitude()));
                    BigDecimal lngSum_1 = BigDecimal.valueOf(param_2.getLongitude()).add(BigDecimal.valueOf(param_1.getLongitude()));
                    BigDecimal lngSum_2 = BigDecimal.valueOf(param_3.getLongitude()).add(BigDecimal.valueOf(param_2.getLongitude()));
                    BigDecimal latDiff_1 = BigDecimal.valueOf(param_2.getLatigude()).subtract(BigDecimal.valueOf(param_1.getLatigude()));
                    BigDecimal latDiff_2 = BigDecimal.valueOf(param_3.getLatigude()).subtract(BigDecimal.valueOf(param_2.getLatigude()));
                    BigDecimal latSum_1 = BigDecimal.valueOf(param_2.getLatigude()).add(BigDecimal.valueOf(param_1.getLatigude()));
                    BigDecimal latSum_2 = BigDecimal.valueOf(param_3.getLatigude()).add(BigDecimal.valueOf(param_2.getLatigude()));

                    BigDecimal xDiff_1 = BigDecimal.valueOf(param_2.getXPixel() - param_1.getXPixel());
                    BigDecimal xDiff_2 = BigDecimal.valueOf(param_3.getXPixel() - param_2.getXPixel());
                    BigDecimal xSum_1 = BigDecimal.valueOf(param_2.getXPixel() + param_1.getXPixel());
                    BigDecimal xSum_2 = BigDecimal.valueOf(param_3.getXPixel() + param_2.getXPixel());

                    BigDecimal yDiff_1 = BigDecimal.valueOf(param_2.getYPixel() - param_1.getYPixel());
                    BigDecimal yDiff_2 = BigDecimal.valueOf(param_3.getYPixel() - param_2.getYPixel());
                    BigDecimal ySum_1 = BigDecimal.valueOf(param_2.getYPixel() + param_1.getYPixel());
                    BigDecimal ySum_2 = BigDecimal.valueOf(param_3.getYPixel() + param_2.getYPixel());

                    BigDecimal xResoLocal = lngDiff_1.multiply(yDiff_2).subtract(lngDiff_2.multiply(yDiff_1)).divide(xDiff_1.multiply(yDiff_2).subtract(xDiff_2.multiply(yDiff_1)), 8, BigDecimal.ROUND_HALF_UP);
                    BigDecimal xRotateLocal = lngDiff_2.multiply(xDiff_1).subtract(lngDiff_1.multiply(xDiff_2)).divide(xDiff_1.multiply(yDiff_2).subtract(xDiff_2.multiply(yDiff_1)), 8, BigDecimal.ROUND_HALF_UP);
                    BigDecimal xPixelLocal = lngSum_1.subtract(xResoLocal.multiply(xSum_1)).subtract(xRotateLocal.multiply(ySum_1)).add(lngSum_2).subtract(xResoLocal.multiply(xSum_2)).subtract(xRotateLocal.multiply(ySum_2)).divide(BigDecimal.valueOf(4), 8, BigDecimal.ROUND_HALF_UP);
                    BigDecimal yRotateLocal = latDiff_1.multiply(yDiff_2).subtract(latDiff_2.multiply(yDiff_1)).divide(xDiff_1.multiply(yDiff_2).subtract(xDiff_2.multiply(yDiff_1)), 8, BigDecimal.ROUND_HALF_UP);
                    BigDecimal yResoLocal = latDiff_2.multiply(xDiff_1).subtract(latDiff_1.multiply(xDiff_2)).divide(xDiff_1.multiply(yDiff_2).subtract(xDiff_2.multiply(yDiff_1)), 8, BigDecimal.ROUND_HALF_UP);
                    BigDecimal yPixelLocal = latSum_1.subtract(yRotateLocal.multiply(xSum_1)).subtract(yResoLocal.multiply(ySum_1)).add(latSum_2).subtract(yRotateLocal.multiply(xSum_2)).subtract(yResoLocal.multiply(ySum_2)).divide(BigDecimal.valueOf(4), 8, BigDecimal.ROUND_HALF_UP);

                    xReso = xReso.doubleValue() > 0 ? xReso.add(xResoLocal).divide(BigDecimal.valueOf(2), 8, BigDecimal.ROUND_HALF_UP) : xResoLocal;
                    xRotate = xRotate.doubleValue() > 0 ? xRotate.add(xRotateLocal).divide(BigDecimal.valueOf(2), 8, BigDecimal.ROUND_HALF_UP) : xRotateLocal;
                    yRotate = yRotate.doubleValue() > 0 ? yRotate.add(yRotateLocal).divide(BigDecimal.valueOf(2), 8, BigDecimal.ROUND_HALF_UP) : yRotateLocal;
                    yReso = yReso.doubleValue() > 0 ? yReso.add(yResoLocal).divide(BigDecimal.valueOf(2), 8, BigDecimal.ROUND_HALF_UP) : yResoLocal;
                    xPixel = xPixel.doubleValue() > 0 ? xPixel.add(xPixelLocal).divide(BigDecimal.valueOf(2), 8, BigDecimal.ROUND_HALF_UP) : xPixelLocal;
                    yPixel = yPixel.doubleValue() > 0 ? yPixel.add(yPixelLocal).divide(BigDecimal.valueOf(2), 8, BigDecimal.ROUND_HALF_UP) : yPixelLocal;
                }
            }
        }

        return new SpatialReference(
                xReso.setScale(8, BigDecimal.ROUND_HALF_UP).doubleValue(),
                xRotate.setScale(8, BigDecimal.ROUND_HALF_UP).doubleValue(),
                yRotate.setScale(8, BigDecimal.ROUND_HALF_UP).doubleValue(),
                yReso.setScale(8, BigDecimal.ROUND_HALF_UP).doubleValue(),
                xPixel.setScale(8, BigDecimal.ROUND_HALF_UP).doubleValue(),
                yPixel.setScale(8, BigDecimal.ROUND_HALF_UP).doubleValue());
    }

}
