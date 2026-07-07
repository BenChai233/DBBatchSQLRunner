package com.benson.dbbatchsqlrunner.config;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * 环境连接信息的持久化适配，兼容旧版本 custom.* 配置。
 *
 * @author zibin.cai
 */
public class EnvironmentConfigStore {
    private static final String KEY_ENV_COUNT = "env.count";
    private static final String KEY_ENV_PREFIX = "env.";
    private static final String KEY_LEGACY_CUSTOM_URL = "custom.dbUrl";
    private static final String KEY_LEGACY_CUSTOM_USER = "custom.username";
    private static final String KEY_LEGACY_CUSTOM_PASS = "custom.password";

    public List<DbConfig> load(Properties props) {
        List<DbConfig> configs = loadSavedEnvironments(props);
        if (!configs.isEmpty()) {
            return configs;
        }

        configs.addAll(DefaultConfigs.orderedDefaults());
        String customUrl = props.getProperty(KEY_LEGACY_CUSTOM_URL, "");
        String customUser = props.getProperty(KEY_LEGACY_CUSTOM_USER, "");
        String customPass = props.getProperty(KEY_LEGACY_CUSTOM_PASS, "");
        configs.add(new DbConfig(DefaultConfigs.ENV_CUSTOM, customUrl, customUser, customPass));
        return configs;
    }

    public void save(Properties props, List<DbConfig> configs) {
        removeSavedEnvironmentProperties(props);
        props.setProperty(KEY_ENV_COUNT, String.valueOf(configs.size()));
        for (int i = 0; i < configs.size(); i++) {
            DbConfig config = configs.get(i);
            String prefix = KEY_ENV_PREFIX + i + ".";
            props.setProperty(prefix + "name", config.getEnvName());
            props.setProperty(prefix + "dbUrl", config.getDbUrl());
            props.setProperty(prefix + "username", config.getUsername());
            props.setProperty(prefix + "password", config.getPassword());
        }
    }

    private List<DbConfig> loadSavedEnvironments(Properties props) {
        int count = parseCount(props.getProperty(KEY_ENV_COUNT));
        Map<String, DbConfig> configs = new LinkedHashMap<>();
        for (int i = 0; i < count; i++) {
            String prefix = KEY_ENV_PREFIX + i + ".";
            String name = trim(props.getProperty(prefix + "name"));
            if (name.isEmpty()) {
                continue;
            }
            configs.put(name, new DbConfig(
                    name,
                    trim(props.getProperty(prefix + "dbUrl")),
                    trim(props.getProperty(prefix + "username")),
                    props.getProperty(prefix + "password", "")));
        }
        return new ArrayList<>(configs.values());
    }

    private int parseCount(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ex) {
            return 0;
        }
    }

    private void removeSavedEnvironmentProperties(Properties props) {
        Iterator<Object> iterator = props.keySet().iterator();
        while (iterator.hasNext()) {
            Object key = iterator.next();
            if (String.valueOf(key).startsWith(KEY_ENV_PREFIX)) {
                iterator.remove();
            }
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
