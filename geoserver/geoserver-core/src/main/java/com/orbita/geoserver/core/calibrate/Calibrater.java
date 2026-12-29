package com.orbita.geoserver.core.calibrate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Calibrater {

    public static SpatialReference calcSpatialReference(CalibrateParam... calibrateParams) {
        List<CalibrateParam> calibrateParamList = new ArrayList<>();
        Collections.addAll(calibrateParamList, calibrateParams);
        return calcSpatialReference(calibrateParamList);
    }

    public static Double[] getPixelFromCoors(SpatialReference spatialReference, Double longitude, Double latitude) {
        BigDecimal A = BigDecimal.valueOf(spatialReference.getXReso());
        BigDecimal B = BigDecimal.valueOf(spatialReference.getYRotate());
        BigDecimal C = BigDecimal.valueOf(spatialReference.getXPixel());
        BigDecimal D = BigDecimal.valueOf(spatialReference.getXRotate());
        BigDecimal E = BigDecimal.valueOf(spatialReference.getYReso());
        BigDecimal F = BigDecimal.valueOf(spatialReference.getYPixel());

        BigDecimal lng = BigDecimal.valueOf(longitude);
        BigDecimal lat = BigDecimal.valueOf(latitude);

        BigDecimal x = lng.multiply(E).subtract(lat.multiply(B)).subtract(C.multiply(E)).add(B.multiply(F)).divide(A.multiply(E).subtract(B.multiply(D)), 8, BigDecimal.ROUND_HALF_UP);
        BigDecimal y = lng.multiply(D).subtract(lat.multiply(A)).subtract(C.multiply(D)).add(A.multiply(F)).divide(B.multiply(D).subtract(A.multiply(E)), 8, BigDecimal.ROUND_HALF_UP);

        return new Double[]{x.setScale(8, BigDecimal.ROUND_HALF_UP).doubleValue(), y.setScale(8, BigDecimal.ROUND_HALF_UP).doubleValue()};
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
