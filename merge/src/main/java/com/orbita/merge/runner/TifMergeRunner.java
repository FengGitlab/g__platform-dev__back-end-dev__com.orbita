package com.orbita.merge.runner;

import com.orbita.merge.util.GeoImageUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class TifMergeRunner implements ApplicationRunner {

    @Value("${tif.dir}")
    private String tifDir;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        GeoImageUtils.loadTif(tifDir, GeoImageUtils.TRUE_COLOR);
        GeoImageUtils.loadTif(tifDir, GeoImageUtils.FALSE_COLOR);
    }

}
