package com.truicompany.trui;

import com.alibaba.fastjson2.JSONObject;

import java.util.Map;

public class ConfigApp {
    public static Map<String, Object> getInstance() {
        if (instance == null) {
            synchronized (Map.class) {
                if (instance == null) {
                    instance = new JSONObject();
                }
            }
        }
        return instance;
    }
    private static Map<String, Object> instance;

    public static void setConfigs(Map<String, Object> configs) {
        instance = configs;
    }
}
