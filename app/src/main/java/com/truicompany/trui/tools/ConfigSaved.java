package com.truicompany.trui.tools;

import android.content.Context;
import com.google.gson.Gson;
import com.truicompany.trui.config.ConfigData;
import java.io.FileOutputStream;
import java.io.IOException;

public class ConfigSaved {
    private static final String CONFIG_FILE_NAME = "config_saved.json";

    /**
     * 将配置数据保存到应用的内部存储中。
     *
     * @param context 应用上下文，用于访问文件系统。
     * @param configData 要保存的配置数据。
     * @return 保存成功返回 true，失败返回 false。
     */
    public static boolean saveConfig(Context context, ConfigData configData) {
        Gson gson = new Gson();
        String configJson = gson.toJson(configData);

        try (FileOutputStream fos = context.openFileOutput(CONFIG_FILE_NAME, Context.MODE_PRIVATE)) {
            fos.write(configJson.getBytes());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
