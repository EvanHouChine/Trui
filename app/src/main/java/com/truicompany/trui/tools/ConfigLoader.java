package com.truicompany.trui.tools;

import android.content.Context;
import android.content.res.AssetManager;
import android.os.Environment;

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
    private static final String CONFIG_FILE_NAME = "config21.5.json";
    private static final int MAX_RETRY = 3;
    private static final long RETRY_DELAY = 1000;

    /**
     * 加载配置文件
     * @param context 上下文
     * @return 配置文件解析后的 Map
     */
    public static File loadConfig(Context context) {
        // 获取应用专属外部存储目录（路径类似：/storage/emulated/0/Android/data/[包名]/files/trui）
        File appExternalDir = new File(context.getExternalFilesDir(null), "trui");
        if (!appExternalDir.exists()) {
            appExternalDir.mkdirs(); // 创建目录（需确保权限已授予）
        }
        File configFile = new File(appExternalDir, "config21.5.json");
        LogUtils.d("ConfigLoader", "尝试加载配置文件: " + configFile.getAbsolutePath() + " 存在状态: " + configFile.exists());
        return configFile;
        /*for (int retryCount = 0; retryCount < MAX_RETRY; retryCount++) {
            try (InputStream in = new FileInputStream(configFile);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                LogUtils.d("ConfigLoader", "配置文件内容: " + sb.toString());
                return JSONObject.parseObject(sb.toString(), Feature.AllowUnQuotedFieldNames).toString();
            } catch (IOException e) {
                LogUtils.e("ConfigLoader", "第" + (retryCount + 1) + "次加载失败: " + e.getMessage());
                if (retryCount == MAX_RETRY - 1) {
                    LogUtils.e("ConfigLoader", "已达最大重试次数(" + MAX_RETRY + "次)，加载失败");
                }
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
        return null;*/
    }

    /**
     * 重置配置
     */
    public static void resetConfig(Context context) {
        AssetManager assetManager = context.getAssets();
        //File targetDir = new File(Environment.getExternalStorageDirectory(), "trui");
        File targetDir = new File(context.getExternalFilesDir(null), "trui");
        File outFile = new File(targetDir, CONFIG_FILE_NAME);

        if (!targetDir.exists() && !targetDir.mkdirs()) {
            LogUtils.e("ConfigLoader", "创建目录失败: " + targetDir.getAbsolutePath());
            return;
        }

        if (outFile.exists() && !outFile.delete()) {
            LogUtils.e("ConfigLoader", "删除旧配置文件失败: " + outFile.getAbsolutePath());
        }

        try (InputStream in = assetManager.open(CONFIG_FILE_NAME);
             FileOutputStream out = new FileOutputStream(outFile)) {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            LogUtils.d("ConfigLoader", "配置文件重置成功: " + outFile.getAbsolutePath());
        } catch (IOException e) {
            LogUtils.e("ConfigLoader", "重置配置文件失败: " + e.getMessage());
        }
    }
}