package com.orbita.satellite.core.util;

import java.net.ConnectException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TleUtils {

    private static final String TLE_URL_PREFIX = "http://www.celestrak.com/cgi-bin/TLE.pl?CATNR=";

    public static List<String> getTleByCodeFromInternet(String code) throws ConnectException {
        String url = TLE_URL_PREFIX + code;

        String requestResult;
        requestResult = HttpClientUtils.doGet(url);

        if (EmptyUtils.isEmpty(requestResult)) {
            throw new ConnectException("can not connect to www.celestrak.com");
        }

        requestResult = requestResult.toUpperCase();
        int begin = requestResult.indexOf("<PRE>") + 5;
        int end = requestResult.indexOf("</PRE>");

        String threeLineStr = requestResult.substring(begin, end).trim();

        List<String> lines = Arrays.stream(threeLineStr.split("\n")).map(String::trim).collect(Collectors.toList());

        if (EmptyUtils.isEmpty(lines) || lines.size() != 3) {
            throw new ConnectException("the result is not supported: \n" + requestResult);
        }

        return lines;
    }

}
