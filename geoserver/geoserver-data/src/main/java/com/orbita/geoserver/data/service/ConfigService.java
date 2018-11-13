package com.orbita.geoserver.data.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConfigService {

    public static final String KEY_JAR_PATH = "manager.config.jar-path";
    public static final String KEY_JAR_RUN = "manager.config.jar-run";
    public static final String KEY_LOG_SAVE = "manager.config.log-save";

    @Autowired
    private Environment environment;

    private ConfigService() {
    }

    public String get(String key) {
        return environment.getProperty(key);
    }

    @SuppressWarnings("unchecked")
    public <E> E get(String key, Class<E> clazz) {
        return (E) get(key);
    }

    @SuppressWarnings("unchecked")
    public <E> List<E> list(String key, Class<E> clazz) {
        return Arrays
                .stream(get(key).split(","))
                .map(String::trim)
                .map(str -> (E) str)
                .collect(Collectors.toList());
    }

}
