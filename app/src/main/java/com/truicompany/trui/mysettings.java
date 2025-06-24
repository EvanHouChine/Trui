package com.truicompany.trui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.truicompany.trui.tools.ConfigSaved;
import com.truicompany.trui.utils.DialogForItem;
import com.truicompany.trui.utils.LogUtils;
import com.truicompany.trui.utils.SettingsPermissionUtils;

import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class mysettings extends AppCompatActivity {
    private ListView listView;
    private Map<String,Object> configMap;
    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            SettingsPermissionUtils.checkAndRequestStoragePermission(this);
            SettingsPermissionUtils.checkAndRequestWriteSettingsPermission(this);
            SettingsPermissionUtils.hasWriteSettingsPermission(this);
            SettingsPermissionUtils.hasStoragePermission(this);
        }
        // 添加窗口类型设置
        getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION);

        setContentView(R.layout.setting);
        // 在onCreate中添加权限检查
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.System.canWrite(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }

        // 恢复亮度配置
        SharedPreferences prefs = getSharedPreferences("display_settings", MODE_PRIVATE);
        String brightnessValue = prefs.getString("brightnessValue", "100%");
        String contrastValue = prefs.getString("contrastValue", "100%");

        TextView ld = findViewById(R.id.ld);
        TextView dbd = findViewById(R.id.dbd);
        TextView gzjl = findViewById(R.id.gzjl);
        TextView szzjm = findViewById(R.id.szzjm);
        TextView orientationTxt = findViewById(R.id.orientationTxt);;


        AtomicInteger jl = new AtomicInteger(),
                pageHome = new AtomicInteger();

        // 从 ConfigApp 获取 Map 类型配置（假设 ConfigApp 已适配）
        configMap = ConfigApp.getInstance(); // 关键修改：假设 ConfigApp 提供 Map 获取方法
        ld.setText("->亮度-当前:" + brightnessValue); // 关键修改：通过工具方法获取
        ld.setOnClickListener(v -> {

            DialogForItem dialogForItem = new DialogForItem(mysettings.this);
            dialogForItem.setData(new ArrayList<String>(){
                {
                    add("25%");
                    add("50%");
                    add("75%");
                    add("100%");
                }
            });
            dialogForItem.setListener(sysShare ->{
                int brightness = 10;
                switch(sysShare) {
                    case "25%": brightness = 190; break;
                    case "50%": brightness = 130; break;
                    case "75%": brightness = 65; break;
                    case "100%": brightness = 1; break;
                }
                // 应用系统亮度设置
                setBrightnessViaSysFS(brightness);
                ld.setText("->亮度-当前:" + sysShare);
                prefs.edit().putString("brightnessValue", sysShare).apply();
                LogUtils.e("亮度设置为: " + sysShare);
            });
            dialogForItem.show();

        });

        dbd.setText("->对比度-当前:" + contrastValue); // 关键修改：通过工具方法获取
        dbd.setOnClickListener(v -> {

            DialogForItem dialogForItem = new DialogForItem(mysettings.this);
            dialogForItem.setData(new ArrayList<String>(){
                {
                    add("25%");
                    add("50%");
                    add("75%");
                    add("100%");
                }
            });
            dialogForItem.setListener(sysShare -> {
                int contrast = 10;
                switch(sysShare) {
                    case "25%": contrast = 25; break;
                    case "50%": contrast = 50; break;
                    case "75%": contrast = 75; break;
                    case "100%": contrast = 100; break;
                }
                // 应用系统对比度设置
                applySystemContrast(contrast);
                dbd.setText("->对比度-当前:" + sysShare);
                prefs.edit().putString("contrastValue", sysShare).apply();
                LogUtils.e("对比度设置为: " + sysShare);
            });
            dialogForItem.show();
        });


        // 设置工作距离（gzjl）
        gzjl.setText("->设置工作距离-当前:" + getMainResolutionJuliUrl(configMap)); // 关键修改：通过工具方法获取
        gzjl.setOnClickListener(v -> {
            DialogForItem dialogForItem = new DialogForItem(mysettings.this);
            dialogForItem.setData(getResolutionJuliUrlList(configMap)); // 关键修改：通过工具方法生成数据列表
            dialogForItem.setListener(sysShare -> {
                updateMainResolution(configMap, sysShare); // 关键修改：通过工具方法更新配置
                if (ConfigSaved.saveConfig(this, configMap)) {
                    LogUtils.e("保存成功");
                    gzjl.setText("->设置工作距离-当前:" + sysShare);
                } else {
                    LogUtils.e("保存失败");
                }
            });
            dialogForItem.show();
        });



        // 设置主界面（szzjm）
        szzjm.setText("->设置主界面-当前:" + getMainPageType(configMap)); // 关键修改：通过工具方法获取
        szzjm.setOnClickListener(v -> {
            DialogForItem dialogForItem = new DialogForItem(mysettings.this);
            dialogForItem.setData(getPageTypeList(configMap)); // 关键修改：通过工具方法生成数据列表
            dialogForItem.setListener(sysShare -> {
                updateMainPage(configMap, sysShare); // 关键修改：通过工具方法更新配置
                if (ConfigSaved.saveConfig(this, configMap)) {
                    LogUtils.e("保存成功");
                    szzjm.setText("->设置主界面-当前:" + sysShare);
                } else {
                    LogUtils.e("保存失败");
                }
            });
            dialogForItem.show();
        });



        orientationTxt.setText("->设置屏幕方向-当前:" + (getOrientation(configMap) == 1 ? "竖屏" : "横屏")); // 关键修改：通过工具方法获取
        orientationTxt.setOnClickListener(v -> {
            DialogForItem dialogForItem = new DialogForItem(mysettings.this);
            dialogForItem.setData(new ArrayList<String>(){
                {
                    add("竖屏");
                    add("横屏");
                }
            }); // 关键修改：通过工具方法生成数据列表
            dialogForItem.setListener(sysShare -> {
                updateOrientation(configMap, sysShare); // 关键修改：通过工具方法更新配置
                if (ConfigSaved.saveConfig(this, configMap)) {
                    LogUtils.e("保存成功");
                    orientationTxt.setText("->设置屏幕方向-当前:" + sysShare);
                }
            });
            dialogForItem.show();
        });


        f(ld);
        f(dbd);
        f(gzjl);
        f(szzjm);
        f(orientationTxt);
        ld.requestFocus();
    }

    private int getOrientation(Map<String, Object> configMap) {
        return (int) configMap.get("orientation");
    }


    // ------------------------- 新增工具方法（关键修改）-------------------------
    /**
     * 获取当前主分辨率的 juliUrl（适配 Map）
     */
    private String getMainResolutionJuliUrl(Map<String, Object> configMap) {
        List<Map<String, Object>> resolutions = (List<Map<String, Object>>) configMap.get("commonResolutions");
        if (resolutions == null) return "";

        for (Map<String, Object> res : resolutions) {
            Map<String, Object> orientations = (Map<String, Object>) res.get("orientations");
            if (orientations == null) continue;

            Map<String, Object> portrait = (Map<String, Object>) orientations.get("portrait");
            Map<String, Object> landscape = (Map<String, Object>) orientations.get("landscape");
            if ((portrait != null && Boolean.TRUE.equals(portrait.get("ishome"))) ||
                    (landscape != null && Boolean.TRUE.equals(landscape.get("ishome")))) {
                String juliUrl = (String) res.get("juliUrl");
                return juliUrl != null ? juliUrl.substring(1) : "";
            }
        }
        return "";
    }

    /**
     * 获取所有分辨率的 juliUrl 列表（适配 Map）
     */
    private ArrayList<String> getResolutionJuliUrlList(Map<String, Object> configMap) {
        ArrayList<String> list = new ArrayList<>();
        List<Map<String, Object>> resolutions = (List<Map<String, Object>>) configMap.get("commonResolutions");
        if (resolutions == null) return list;

        for (Map<String, Object> res : resolutions) {
            String juliUrl = (String) res.get("juliUrl");
            if (juliUrl != null) {
                list.add(juliUrl.substring(1));
            }
        }
        return list;
    }

    /**
     * 更新主分辨率配置（适配 Map）
     */
    private void updateMainResolution(Map<String, Object> configMap, String targetJuli) {
        int orientation = getApplicationContext().getResources().getConfiguration().orientation;
        List<Map<String, Object>> resolutions = (List<Map<String, Object>>) configMap.get("commonResolutions");
        if (resolutions == null) return;

        for (Map<String, Object> res : resolutions) {
            String juliUrl = (String) res.get("juliUrl");
            String currentJuli = juliUrl != null ? juliUrl.substring(1) : "";
            Map<String, Object> orientations = (Map<String, Object>) res.get("orientations");
            if (orientations == null) continue;

            // 处理竖屏/横屏方向的 ishome 字段
            Map<String, Object> directionMap = (orientation == 1)
                    ? (Map<String, Object>) orientations.get("portrait")
                    : (Map<String, Object>) orientations.get("landscape");

            if (directionMap != null) {
                boolean isTarget = currentJuli.equals(targetJuli);
                directionMap.put("ishome", isTarget); // 关键修改：设置 ishome 字段
                orientations.put(orientation == 1 ? "portrait" : "landscape", directionMap);
            }
        }
    }

    /**
     * 获取当前主页面的 pageType（适配 Map）
     */
    private String getMainPageType(Map<String, Object> configMap) {
        List<Map<String, Object>> pages = (List<Map<String, Object>>) configMap.get("pages");
        if (pages == null) return "";

        for (Map<String, Object> page : pages) {
            if (Boolean.TRUE.equals(page.get("ishome"))) {
                String pageType = (String) page.get("pageType");
                return pageType != null ? pageType : "";
            }
        }
        return "";
    }

    /**
     * 获取所有页面的 pageType 列表（适配 Map）
     */
    private ArrayList<String> getPageTypeList(Map<String, Object> configMap) {
        ArrayList<String> list = new ArrayList<>();
        List<Map<String, Object>> pages = (List<Map<String, Object>>) configMap.get("pages");
        if (pages == null) return list;

        for (Map<String, Object> page : pages) {
            String pageType = (String) page.get("pageType");
            if (pageType != null) {
                list.add(pageType);
            }
        }
        return list;
    }

    /**
     * 更新主页面配置（适配 Map）
     */
    private void updateOrientation(Map<String, Object> configMap, String thisOrientation) {

        if (thisOrientation == null) return;
        configMap.put("orientation", Objects.equals(thisOrientation,"竖屏") ? 1 : 2); // 关键修改：设置 orientation 字段
    }

    /**
     * 更新主页面配置（适配 Map）
     */
    private void updateMainPage(Map<String, Object> configMap, String targetPageType) {
        List<Map<String, Object>> pages = (List<Map<String, Object>>) configMap.get("pages");
        if (pages == null) return;

        for (Map<String, Object> page : pages) {
            String pageType = (String) page.get("pageType");
            String currentType = pageType != null ? pageType : "";
            boolean isTarget = currentType.equals(targetPageType);
            page.put("ishome", isTarget); // 关键修改：设置 ishome 字段
        }
    }

    private boolean isWindowTokenValid() {
        try {
            return !isFinishing() && !isDestroyed() &&
                    getWindow() != null &&
                    getWindow().getDecorView() != null &&
                    getWindow().getDecorView().getWindowToken() != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 确保窗口有输入焦点
        if (!isFinishing() && !isDestroyed()) {
            getWindow().getDecorView().setFocusable(true);
            getWindow().getDecorView().setFocusableInTouchMode(true);
            getWindow().getDecorView().requestFocus();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 清理输入相关资源
        getWindow().getDecorView().setFocusable(false);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        ConfigApp.setConfigs(configMap);
        setResult(RESULT_OK);
        finish();

    }

    /**
     * 通过sys文件系统设置亮度
     * @param brightness 亮度值(0.0-1.0)
     */
    private void setBrightnessViaSysFS(int brightness) {
        try {
            // 检查是否有修改系统设置的权限（已在 onCreate 中请求）
            if (!Settings.System.canWrite(this)) {
                LogUtils.e("无修改系统亮度权限");
                return;
            }

            // 将自定义亮度值（0-100）转换为系统亮度范围（0-255）
            int systemBrightness = (int) (brightness * 2.55f); // 100 -> 255, 25 -> 63.75（取整）

            // 通过系统 API 设置亮度
            Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS,
                    systemBrightness);

            LogUtils.d("系统亮度设置成功: " + brightness + "%（对应系统值: " + systemBrightness + "）");
        } catch (Exception e) {
            LogUtils.e("设置亮度失败: " + e.getMessage());
        } finally {
            // 保存自定义亮度值到 SharedPreferences（保持原有逻辑）
            SharedPreferences prefs = getSharedPreferences("display_settings", MODE_PRIVATE);
            prefs.edit().putInt("brightness", brightness).apply();
        }
    }

    /**
     * 应用系统对比度设置（修正亮度/对比度混淆问题）
     * @param contrast 自定义对比度值（0-100）
     */
    private void applySystemContrast(int contrast) {
        if (!isWindowTokenValid()) {
            return;
        }

        try {
            // 移除错误的亮度设置（原 params.screenBrightness = contrast）
            View rootView = getWindow().getDecorView().getRootView();
            if (rootView != null && rootView.getBackground() != null) {
                ColorMatrix matrix = new ColorMatrix();

                // 对比度调整逻辑优化：将 0-100 转换为合理的缩放因子（0.5-2.0 为例）
                float contrastScale = 0.5f + (contrast / 100.0f) * 1.5f; // 0% -> 0.5, 100% -> 2.0
                float[] contrastArray = new float[] {
                        contrastScale, 0, 0, 0, -128 * (contrastScale - 1), // 红色通道
                        0, contrastScale, 0, 0, -128 * (contrastScale - 1), // 绿色通道
                        0, 0, contrastScale, 0, -128 * (contrastScale - 1), // 蓝色通道
                        0, 0, 0, 1, 0 // 透明度通道
                };
                matrix.set(contrastArray);

                // 应用对比度滤镜
                rootView.getBackground().setColorFilter(new ColorMatrixColorFilter(matrix));
            }
        } catch (Exception e) {
            LogUtils.e("应用对比度失败: " + e.getMessage());
        } finally {
            SharedPreferences prefs = getSharedPreferences("display_settings", MODE_PRIVATE);
            prefs.edit().putInt("contrast", contrast).apply(); // 保持存储逻辑一致
        }
    }

    private void f(View but){
        but.setFocusable(true);
        but.setFocusableInTouchMode(false);
    }
}

