package com.orbita.envi.service;

import com.orbita.geoserver.core.calibrate.CalibrateParam;

import java.io.IOException;
import java.util.List;

public interface EnviService {
    String getTifPrefix();

    String getEnviPath();

    void runCheckAsync(String tifPath, List<CalibrateParam> calibrateParams, Boolean isCurrView);

    void runCheck(String tifPath, List<CalibrateParam> calibrateParams, Boolean isCurrView) throws IOException;
}
