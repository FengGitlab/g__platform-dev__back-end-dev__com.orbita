package com.orbita.obdreq.core.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class JsonUtils {

	private final static ObjectMapper objectMapper = new ObjectMapper();

	private JsonUtils() {}

	public static String writeValueAsString(Object value) {
		try {
			return objectMapper.writeValueAsString(value);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public static Map<String, Object> readMapValue(String content) {
		try {
			return cast(objectMapper.readValue(content, Map.class));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return Maps.newHashMap();
	}

	public static List<Object> readListValue(String content) {
		try {
			return cast(objectMapper.readValue(content, List.class));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return Lists.newArrayList();
	}

	@SuppressWarnings("unchecked")
	public static <T> T cast(Object obj) {
		return (T) obj;
	}

}
