package com.truicompany.trui.tools;

import android.content.Context;

import com.google.gson.Gson;
import com.truicompany.trui.config.ConfigData;
import com.truicompany.trui.utils.LogUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ConfigLoader {
    private static final String CONFIG_FILE_NAME = "config.json";
    private static final Gson GSON = new Gson();

    /**
     * 从 assets 目录加载配置文件并解析为 ConfigData 对象。
     *
     * @param context 应用上下文，用于访问 assets 目录。
     * @return 解析成功返回 ConfigData 对象，失败返回 null。
     */
    public static ConfigData loadConfig(Context context) {
        File configFile = new File("/storage/emulated/0/trui", CONFIG_FILE_NAME);
        ConfigData config = null;
        int retryCount = 0;
        while (retryCount < 3 && config == null) {
            try (InputStream is = new FileInputStream(configFile);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return GSON.fromJson(sb.toString(), ConfigData.class);
            } catch (Exception e) {
                retryCount++;
                if (retryCount >= 3) {
                    LogUtils.e("ConfigLoader", "配置文件加载失败，已达最大重试次数");
                } else {
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        return config;
    }
}
