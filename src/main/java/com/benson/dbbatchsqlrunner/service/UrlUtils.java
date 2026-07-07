package com.benson.dbbatchsqlrunner.service;

public final class UrlUtils {
    private static final String DEFAULT_PARAMS = "useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private UrlUtils() {
    }

    public static String normalizeBaseUrl(String dbUrl) {
        String url = dbUrl.trim();
        int q = url.indexOf('?');
        String params = null;
        if (q >= 0) {
            params = url.substring(q + 1);
            url = url.substring(0, q);
        }
        if (!url.endsWith("/")) {
            url = url + "/";
        }
        if (params == null || params.isEmpty()) {
            params = DEFAULT_PARAMS;
        }
        return url + "?" + params;
    }

    public static String buildDbUrl(String baseUrlWithParams, String dbName) {
        int q = baseUrlWithParams.indexOf('?');
        if (q < 0) {
            return baseUrlWithParams + dbName;
        }
        String prefix = baseUrlWithParams.substring(0, q);
        String params = baseUrlWithParams.substring(q);
        return prefix + dbName + params;
    }
}
