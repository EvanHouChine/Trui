package com.truicompany.trui.tools;

import android.content.Context;
import android.os.Environment;

import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.truicompany.trui.model.*;
import com.truicompany.trui.utils.LogUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class ConfigSaved {
    private static final String CONFIG_FILE_NAME = "config.json";

    /**
     * 保存配置到应用私有外部存储目录（无需存储权限）
     * @param context 上下文，用于获取私有目录
     * @param configData 要保存的配置数据
     * @return 保存成功返回 true
     */
    public static boolean saveConfig(Context context, Configs configData) {
        // 参数校验
        if (context == null || configData == null) {
            LogUtils.e("ConfigSaved", "saveConfig失败：参数为空");
            return false;
        }

        try (FileOutputStream fos = new FileOutputStream(new File(Environment.getExternalStorageDirectory()+"/trui", CONFIG_FILE_NAME));
             BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(fos))){

            // 显式捕获 Fastjson 序列化异常
            String jsonStr = JSONObject.toJSONString(configData,
                    JSONWriter.Feature.PrettyFormat,
                    JSONWriter.Feature.WriteMapNullValue);

            LogUtils.d("ConfigSaved", "保存的配置内容: " + jsonStr);
            bw.write(jsonStr);
            bw.flush();
            return true;

        } catch (JSONException e) {
            // 打印 Fastjson 序列化失败的详细原因（关键！）
            LogUtils.e("ConfigSaved", "Fastjson 序列化失败: " + e.getMessage(), e);
            return false;
        } catch (IOException e) {
            LogUtils.e("ConfigSaved", "文件写入失败: " + e.getMessage());
            return false;
        }
    }


}
