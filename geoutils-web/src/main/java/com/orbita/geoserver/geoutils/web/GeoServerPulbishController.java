package com.orbita.geoserver.geoutils.web;

import com.orbita.geoserver.geoutils.service.GeoServerService;
import com.orbita.geoserver.geoutils.view.OperationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("geoserver/publish")
public class GeoServerPulbishController {

    @Autowired
    private GeoServerService geoServerService;

    @GetMapping("shape")
    public OperationResult publishLocalShape() {
        geoServerService.asyncPublishLocalShapes();
        return OperationResult.buildSuccessResult("本地Shape文件发布中");
    }

    @GetMapping("tiff")
    public OperationResult publishLocalTiff() {
        geoServerService.asyncPublishLocalTiffs();
        return OperationResult.buildSuccessResult("本地Tiff文件发布中");
    }

}
