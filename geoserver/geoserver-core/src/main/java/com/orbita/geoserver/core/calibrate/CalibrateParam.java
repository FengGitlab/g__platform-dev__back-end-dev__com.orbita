package com.orbita.geoserver.core.calibrate;

import java.io.Serializable;

public class CalibrateParam implements Serializable {

    private Double longitude;

    private Double latigude;

    private Double xPixel;

    private Double yPixel;

    private Double elevation;

    public CalibrateParam() {
    }

    public CalibrateParam(Double longitude, Double latigude, Double xPixel, Double yPixel, Double elevation) {
        this.longitude = longitude;
        this.latigude = latigude;
        this.xPixel = xPixel;
        this.yPixel = yPixel;
        this.elevation = elevation;
    }

    public Double getLongitude() {
        return longitude;
    }

    public CalibrateParam setLongitude(Double longitude) {
        this.longitude = longitude;
        return this;
    }

    public Double getLatigude() {
        return latigude;
    }

    public CalibrateParam setLatigude(Double latigude) {
        this.latigude = latigude;
        return this;
    }

    public Double getXPixel() {
        return xPixel;
    }

    public CalibrateParam setXPixel(Double xPixel) {
        this.xPixel = xPixel;
        return this;
    }

    public Double getYPixel() {
        return yPixel;
    }

    public CalibrateParam setYPixel(Double yPixel) {
        this.yPixel = yPixel;
        return this;
    }

    public Double getElevation() {
        return elevation;
    }

    public CalibrateParam setElevation(Double elevation) {
        this.elevation = elevation;
        return this;
    }

}
