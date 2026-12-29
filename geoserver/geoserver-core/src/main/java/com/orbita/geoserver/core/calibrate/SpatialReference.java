package com.orbita.geoserver.core.calibrate;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SpatialReference {

    private Double xReso = 1.0;
    private Double xRotate = 0.0;
    private Double yRotate = 0.0;
    private Double yReso = 1.0;
    private Double xPixel = 0.5;
    private Double yPixel = 0.5;

    public SpatialReference() {
    }

    public SpatialReference(Double xReso, Double xRotate, Double yRotate, Double yReso, Double xPixel, Double yPixel) {
        this.xReso = xReso;
        this.xRotate = xRotate;
        this.yRotate = yRotate;
        this.yReso = yReso;
        this.xPixel = xPixel;
        this.yPixel = yPixel;
    }

    public List<Double> getParams() {
        List<Double> params = new ArrayList<>();
        params.add(xReso);
        params.add(xRotate);
        params.add(yRotate);
        params.add(yReso);
        params.add(xPixel);
        params.add(yPixel);
        return params;
    }

    public void setParams(List<Double> params) {
        setXReso(params.get(0));
        setXRotate(params.get(1));
        setYRotate(params.get(2));
        setYReso(params.get(3));
        setXPixel(params.get(4));
        setYPixel(params.get(5));
    }

    @Override
    public String toString() {
        return "SpatialReference{" +
                "xReso=" + xReso +
                ", xRotate=" + xRotate +
                ", yRotate=" + yRotate +
                ", yReso=" + yReso +
                ", xPixel=" + xPixel +
                ", yPixel=" + yPixel +
                '}';
    }

}
