package com.orbita.obdreq.core.util;

import com.google.common.collect.Maps;
import com.orbita.obdreq.core.annotation.MetaData;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.Map;

public class EnumUtils {

    private EnumUtils() {
    }

    private static Map<Class<?>, Map<Enum<?>, String>> enumDatasContainer = Maps.newHashMap();

    /**
     * 基于Enum类返回对应的key-value Map构建对象
     *
     * @param enumClass
     * @return
     */
    public static Map<Enum<?>, String> getEnumDataMap(Class<? extends Enum> enumClass) {
        Map<Enum<?>, String> enumDataMap = enumDatasContainer.get(enumClass);
        if (enumDataMap != null) {
            return enumDataMap;
        }
        enumDataMap = Maps.newLinkedHashMap();
        enumDatasContainer.put(enumClass, enumDataMap);
        Field[] fields = enumClass.getFields();
        for (Field field : fields) {
            String name = field.getName();
            String label = name;
            MetaData entityComment = field.getAnnotation(MetaData.class);
            if (entityComment != null) {
                label = entityComment.value();
            }
            enumDataMap.put(Enum.valueOf(enumClass, name), label);
        }
        return enumDataMap;
    }

    /**
     * 判断某个字符串是否在enum值中,若为空或不在，返回false，在返回true
     *
     * @param enumClass enum类
     * @param value     需要判断的字符串数值
     * @return
     */
    public static boolean containsEnum(Class<? extends Enum> enumClass, String value) {
        if (StringUtils.isEmpty(value)) {
            return false;
        }
        for (Field field : enumClass.getFields()) {
            if (field.getName().equals(value)) {
                return true;
            }
        }

        return false;
    }
}
