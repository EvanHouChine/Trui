package com.truicompany.trui.tools;

import android.content.Context;
import android.os.Environment;

import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;

import com.truicompany.trui.utils.LogUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Map;

public class ConfigSaved {
    private static final String CONFIG_FILE_NAME = "config.json";

    /**
     * 保存配置到应用私有外部存储目录（无需存储权限）
     * @param context 上下文，用于获取私有目录
     * @param configMap 要保存的配置数据Map
     * @return 保存成功返回 true
     */
    public static boolean saveConfig(Context context, Map<String, Object> configMap) {  // 关键修改：参数类型调整
        // 参数校验（新增Map空值校验）
        if (context == null || configMap == null || configMap.isEmpty()) {  // 新增Map空值校验
            LogUtils.e("ConfigSaved", "saveConfig失败：参数为空或Map为空");
            return false;
        }

        try (FileOutputStream fos = new FileOutputStream(new File(Environment.getExternalStorageDirectory()+"/trui", CONFIG_FILE_NAME));
             BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(fos))){

            // 显式捕获 Fastjson 序列化异常（Map直接序列化）
            String jsonStr = JSONObject.toJSONString(configMap,  // 关键修改：序列化Map对象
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
