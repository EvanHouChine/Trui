package com.truicompany.trui;

import com.truicompany.trui.model.*;

public class ConfigApp {
    public static Configs getInstance() {
        if (instance == null) {
            synchronized (Configs.class) {
                if (instance == null) {
                    instance = new Configs();
                }
            }
        }
        return instance;
    }
    private static Configs instance;

    public static void setConfigs(Configs configs) {
        instance = configs;
    }
}
