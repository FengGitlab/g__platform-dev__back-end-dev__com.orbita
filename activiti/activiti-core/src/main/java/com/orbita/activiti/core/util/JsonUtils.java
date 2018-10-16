package com.orbita.activiti.core.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonUtils {

    private final static ObjectMapper objectMapper = new ObjectMapper();

    private JsonUtils() {
    }

    public static String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> readMapValue(String content) {
        try {
            return objectMapper.readValue(content, Map.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new HashMap<>(0);
    }

    @SuppressWarnings("unchecked")
    public static List<Object> readListValue(String content) {
        try {
            return objectMapper.readValue(content, List.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>(0);
    }

}
