package com.orbita.satellite.core.util;

import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class HttpClientUtils {

    private static final CloseableHttpClient httpClient;

    public static final String CHARSET_UTF8 = "UTF-8";

    static {
        RequestConfig config = RequestConfig.custom().setConnectTimeout(6000).setSocketTimeout(6000).build();
        httpClient = HttpClientBuilder.create().setDefaultRequestConfig(config).build();
    }

    public static String doGet(String url) {
        return doGet(url, null, null, CHARSET_UTF8);
    }

    public static String doGet(String url, String charset) {
        return doGet(url, null, null, charset);
    }

    public static String doGet(String url, Map<String, String> params) {
        return doGet(url, params, null, CHARSET_UTF8);
    }

    public static String doGet(String url, Map<String, String> params, Map<String, String> headers) {
        return doGet(url, params, headers, CHARSET_UTF8);
    }

    public static String doPost(String url, Map<String, String> params) {
        return doPost(url, params, null, CHARSET_UTF8);
    }

    public static String doPost(String url, Map<String, String> params, Map<String, String> headers) {
        return doPost(url, params, headers, CHARSET_UTF8);
    }

    public static String doPost(String url, String sendData) {
        return doPost(url, sendData, null, CHARSET_UTF8);
    }

    public static String doPost(String url, String sendData, Map<String, String> headers) {
        return doPost(url, sendData, headers, CHARSET_UTF8);
    }

    /**
     * HTTP Get 获取内容
     *
     * @param url     请求的url地址 ?之前的地址
     * @param params  请求的参数
     * @param charset 编码格式
     * @return 页面内容
     */
    public static String doGet(String url, Map<String, String> params, Map<String, String> headers, String charset) {
        if (EmptyUtils.isEmpty(url)) {
            throw new NullPointerException("Parameter url is null");
        }
        if (EmptyUtils.isEmpty(charset)) {
            charset = CHARSET_UTF8;
        }
        try {
            if (EmptyUtils.isNotEmpty(params)) {
                List<NameValuePair> pairs = Lists.newArrayList();
                params.forEach((k, v) -> {
                    pairs.add(new BasicNameValuePair(k, v));
                });
                url += "?" + EntityUtils.toString(new UrlEncodedFormEntity(pairs));
            }

            HttpGet httpGet = new HttpGet(url);
            if (EmptyUtils.isNotEmpty(headers)) {
                headers.forEach(httpGet::addHeader);
            }

            CloseableHttpResponse response = httpClient.execute(httpGet);
            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode != HttpStatus.SC_OK) {
                httpGet.abort();
                throw new RuntimeException("Status code: " + statusCode);
            }
            HttpEntity entity = response.getEntity();
            String result = null;
            if (entity != null) {
                result = EntityUtils.toString(entity, charset);
            }
            EntityUtils.consume(entity);
            response.close();
            return result;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * HTTP Post 获取内容
     *
     * @param url     请求的url地址 ?之前的地址
     * @param params  请求的参数
     * @param charset 编码格式
     * @return 页面内容
     */
    public static String doPost(String url, Map<String, String> params, Map<String, String> headers, String charset) {
        if (EmptyUtils.isEmpty(url)) {
            throw new NullPointerException("Parameter url is null");
        }
        if (EmptyUtils.isEmpty(charset)) {
            charset = CHARSET_UTF8;
        }
        try {
            HttpPost httpPost = new HttpPost(url);

            if (EmptyUtils.isNotEmpty(params)) {
                List<NameValuePair> pairs = Lists.newArrayList();
                params.forEach((k, v) -> {
                    pairs.add(new BasicNameValuePair(k, v));
                });
                httpPost.setEntity(new UrlEncodedFormEntity(pairs));
            }

            if (EmptyUtils.isNotEmpty(headers)) {
                headers.forEach(httpPost::addHeader);
            }

            CloseableHttpResponse response = httpClient.execute(httpPost);
            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode != HttpStatus.SC_OK) {
                httpPost.abort();
                throw new RuntimeException("Status code: " + statusCode);
            }

            HttpEntity entity = response.getEntity();
            String result = null;
            if (entity != null) {
                result = EntityUtils.toString(entity, charset);
            }
            EntityUtils.consume(entity);
            response.close();
            return result;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String doPost(String url, String sendData, Map<String, String> headers, String charset) {
        if (StringUtils.isBlank(url)) {
            return null;
        }
        if (EmptyUtils.isEmpty(charset)) {
            charset = CHARSET_UTF8;
        }
        try {
            HttpPost httpPost = new HttpPost(url);

            if (EmptyUtils.isNotEmpty(headers)) {
                headers.forEach(httpPost::addHeader);
            }

            StringEntity reqEntity = new StringEntity(sendData, CHARSET_UTF8);
            reqEntity.setContentType("application/json;charset=utf-8");
            httpPost.setEntity(reqEntity);

            CloseableHttpResponse response = httpClient.execute(httpPost);
            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode != HttpStatus.SC_OK) {
                httpPost.abort();
                throw new RuntimeException("Status code: " + statusCode);
            }

            HttpEntity entity = response.getEntity();
            String result = null;
            if (entity != null) {
                result = EntityUtils.toString(entity, charset);
            }
            EntityUtils.consume(entity);
            response.close();
            return result;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

}
