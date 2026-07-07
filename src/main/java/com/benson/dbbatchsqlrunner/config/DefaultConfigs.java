package com.benson.dbbatchsqlrunner.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DefaultConfigs {
    public static final String ENV_LOCAL = "local";
    public static final String ENV_TEST = "test";
    public static final String ENV_UAT = "uat";
    public static final String ENV_CUSTOM = "custom";

    private static final Map<String, DbConfig> DEFAULTS;

    static {
        Map<String, DbConfig> map = new HashMap<>();
        // 默认只初始化环境名称，真实连接信息通过界面保存到本地配置文件。
        map.put(ENV_LOCAL, new DbConfig(ENV_LOCAL, "", "", ""));
        map.put(ENV_TEST, new DbConfig(ENV_TEST, "", "", ""));
        map.put(ENV_UAT, new DbConfig(ENV_UAT, "", "", ""));
        DEFAULTS = Collections.unmodifiableMap(map);
    }

    private DefaultConfigs() {
    }

    public static Map<String, DbConfig> all() {
        return DEFAULTS;
    }

    public static List<DbConfig> orderedDefaults() {
        List<DbConfig> configs = new ArrayList<>();
        configs.add(DEFAULTS.get(ENV_LOCAL));
        configs.add(DEFAULTS.get(ENV_TEST));
        configs.add(DEFAULTS.get(ENV_UAT));
        return configs;
    }
}
