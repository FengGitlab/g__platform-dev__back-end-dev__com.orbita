package com.orbita.envi.service.impl;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.envi.service.EnviService;
import com.orbita.geoserver.core.calibrate.CalibrateParam;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

@Service
@Component
public class EnviServiceImpl implements EnviService {

    @Value("${calibrate.tif.prefix}")
    private String tifPrefix;

    @Value("${calibrate.envi.exe.path}")
    private String enviPath;

    @Override
    public String getTifPrefix() {
        return tifPrefix;
    }

    @Override
    public String getEnviPath() {
        return enviPath;
    }

    private String writeTxt(String tifPath, List<CalibrateParam> calibrateParams) throws IOException {
        StringBuilder txtContentBuilder = new StringBuilder()
                .append("4").append("\r\n")
                .append("\r\n");
        for (int i = 0; i < calibrateParams.size(); i++) {
            CalibrateParam calibrateParam = calibrateParams.get(i);
            txtContentBuilder
                    .append(i + 1).append("\t")
                    .append(Math.abs(calibrateParam.getYPixel())).append("\t")
                    .append(Math.abs(calibrateParam.getXPixel())).append("\t")
                    .append(calibrateParam.getLatigude()).append("\t")
                    .append(calibrateParam.getLongitude()).append("\t")
                    .append(calibrateParam.getElevation()).append("\r\n");
        }
        String txtContent = txtContentBuilder.toString();
        String txtPath = FilenameUtils.removeExtension(tifPath) + "_envi.txt";
        FileUtils.writeStringToFile(new File(txtPath), txtContent, "UTF-8");
        return txtPath;
    }

    @Override
    public void runCheckAsync(String tifPath, List<CalibrateParam> calibrateParams, Boolean isCurrView) {
        new Thread(() -> {
            try {
                runCheck(tifPath, calibrateParams, isCurrView);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void runCheck(String tifPath, List<CalibrateParam> calibrateParams, Boolean isCurrView) throws IOException {
        File tifFile = new File(tifPath);
        if (!tifFile.exists() || !tifFile.isFile()) {
            throw new FileNotFoundException("tif file not exists");
        }

        String txtPath = writeTxt(tifPath, calibrateParams);
        String bandPath = tifFile.getParentFile().getParent();
        String rpcPath = FilenameUtils.removeExtension(tifPath) + "_rpc.txt";
        String ccdNumber = FilenameUtils.getBaseName(tifPath).split("_")[6].replace("CCD", "");

        if (isCurrView) {
            enviPath = enviPath + File.separator + "Main_RPC_Corrected.exe";
        } else {
            enviPath = enviPath + File.separator + "Main_RPC_Corrected_Single.exe";
        }

        String command = enviPath + " " + bandPath + " " + rpcPath + " " + txtPath + " " + ccdNumber;

        Process process = Runtime.getRuntime().exec(command);
        try {
            Thread.sleep(60000);
            process.destroyForcibly();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
