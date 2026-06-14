package com.truicompany.trui.tools;

import android.content.Context;

import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.JSONObject;
import com.truicompany.trui.utils.LogUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ConfigLoader {
    private static final String CONFIG_FILE_NAME = "config.json";
    private static final int MAX_RETRY = 3;
    private static final long RETRY_DELAY = 1000;

    private static File getConfigDir(Context context) {
        File dir = new File(context.getExternalFilesDir(null), "trui");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    /**
     * 加载配置文件
     */
    public static Map<String, Object> loadConfig(Context context) {
        File configFile = new File(getConfigDir(context), CONFIG_FILE_NAME);
        LogUtils.d("ConfigLoader", "加载配置文件: " + configFile.getAbsolutePath() + " 存在: " + configFile.exists());

        for (int retryCount = 0; retryCount < MAX_RETRY; retryCount++) {
            try (InputStream in = new FileInputStream(configFile);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return JSONObject.parseObject(sb.toString(), Feature.AllowUnQuotedFieldNames);
            } catch (IOException e) {
                LogUtils.e("ConfigLoader", "第" + (retryCount + 1) + "次加载失败: " + e.getMessage());
                if (retryCount == MAX_RETRY - 1) break;
                try {
                    Thread.sleep(RETRY_DELAY);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            } catch (Exception e) {
                LogUtils.e("ConfigLoader", "配置解析失败: " + e.getMessage());
                return null;
            }
        }
        return null;
    }

    /**
     * 从 assets 重置配置到应用私有目录
     */
    public static void resetConfig(Context context) {
        File outFile = new File(getConfigDir(context), CONFIG_FILE_NAME);

        if (outFile.exists() && !outFile.delete()) {
            LogUtils.e("ConfigLoader", "删除旧配置文件失败");
        }

        try (InputStream in = context.getAssets().open(CONFIG_FILE_NAME);
             FileOutputStream out = new FileOutputStream(outFile)) {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            LogUtils.d("ConfigLoader", "配置文件重置成功");
        } catch (IOException e) {
            LogUtils.e("ConfigLoader", "重置配置文件失败: " + e.getMessage());
        }
    }
}
