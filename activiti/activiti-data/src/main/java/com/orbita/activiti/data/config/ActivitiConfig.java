package com.orbita.activiti.data.config;

import org.activiti.engine.ProcessEngineConfiguration;
import org.activiti.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.activiti.engine.impl.interceptor.CommandInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class ActivitiConfig {

    private final String FONT_NAME;

    @Autowired
    public ActivitiConfig(Environment environment) {
        FONT_NAME = environment.getProperty("activiti.font");
    }

//    @Bean
//    public ProcessEngineConfiguration getProcessEngineConfiguration(ProcessEngineConfiguration configuration) {
//        configuration.setActivityFontName(FONT_NAME);
//        configuration.setLabelFontName(FONT_NAME);
//        return configuration;
//    }

}
