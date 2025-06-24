package com.truicompany.trui.tools;

import android.content.Context;
import android.content.res.AssetManager;
import android.os.Environment;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONReader;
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
import java.util.Arrays;
import java.util.Map;

public class ConfigLoader {
    private static final String CONFIG_FILE_NAME = "config.json";
    private static final int MAX_RETRY = 3; // 合理的最大重试次数（3次）
    private static final long RETRY_DELAY = 1000; // 重试间隔1秒
    /**
     * 从 assets 目录加载配置文件并解析为 ConfigData 对象。
     *
     * @param context 应用上下文，用于访问 assets 目录。
     * @return 解析成功返回 ConfigData 对象，失败返回 null。
     */
    public static Map<String, Object> loadConfig(Context context) {
        File configDir = new File(Environment.getExternalStorageDirectory(), "trui"); // 更安全的路径拼接
        File configFile = new File(configDir, CONFIG_FILE_NAME);
        LogUtils.d("ConfigLoader", "尝试加载配置文件: " + configFile.getAbsolutePath() + " 存在状态: " + configFile.exists());

        for (int retryCount = 0; retryCount < MAX_RETRY; retryCount++) {
            try (InputStream is = new FileInputStream(configFile);//context.getAssets().open(CONFIG_FILE_NAME);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }

                // 修改日志输出方式，直接输出字符串内容
                LogUtils.d("ConfigLoader", "配置文件内容: " + sb.toString());

                // 添加Fastjson的解析配置
                return JSONObject.parseObject(
                        sb.toString(),
                        Feature.AllowUnQuotedFieldNames
                );

            } catch (IOException e) {
                LogUtils.e("ConfigLoader", "第" + (retryCount + 1) + "次加载失败: " + e.getMessage());
                if (retryCount == MAX_RETRY - 1) {
                    LogUtils.e("ConfigLoader", "已达最大重试次数(" + MAX_RETRY + "次)，加载失败");
                    break;
                }
                try {
                    Thread.sleep(RETRY_DELAY);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break; // 中断后退出重试
                }
            } catch (Exception e) { // 捕获JSON解析等其他异常
                LogUtils.e("ConfigLoader", "配置解析失败: " + e.getMessage());
                return null;
            }
        }
        return null;
    }

    /**
     * 重置配置
     */
    public static void resetConfig(Context context) {
        AssetManager assetManager = context.getAssets();
        File targetDir = new File(Environment.getExternalStorageDirectory(), "trui");
        File outFile = new File(targetDir, CONFIG_FILE_NAME);

        // 创建目标目录（带错误日志）
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            LogUtils.e("ConfigLoader", "创建目录失败: " + targetDir.getAbsolutePath());
            return;
        }

        // 删除旧文件（记录详细信息）
        if (outFile.exists() && !outFile.delete()) {
            LogUtils.e("ConfigLoader", "删除旧配置文件失败: " + outFile.getAbsolutePath());
        }

        // 使用try-with-resources自动关闭流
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
