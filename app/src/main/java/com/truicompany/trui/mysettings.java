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
import android.window.OnBackInvokedDispatcher;

import androidx.appcompat.app.AppCompatActivity;

import com.truicompany.trui.model.*;
import com.truicompany.trui.tools.ConfigLoader;
import com.truicompany.trui.tools.ConfigSaved;
import com.truicompany.trui.utils.ConfigDataUtil;
import com.truicompany.trui.utils.DialogForItem;
import com.truicompany.trui.utils.LogUtils;
import com.truicompany.trui.utils.SettingsPermissionUtils;

import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class mysettings extends AppCompatActivity {
    private ListView listView;
    private Configs configData;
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

        // 恢复亮度设置
        SharedPreferences prefs = getSharedPreferences("display_settings", MODE_PRIVATE);
        float savedBrightness = prefs.getFloat("brightness", 1.0f);
        setBrightnessViaSysFS(savedBrightness);

        // 恢复对比度设置
        float savedContrast = prefs.getFloat("contrast", 1.0f);
        applySystemContrast(savedContrast);



        TextView ld = findViewById(R.id.ld);
        TextView dbd = findViewById(R.id.dbd);
        TextView gzjl = findViewById(R.id.gzjl);
        TextView szzjm = findViewById(R.id.szzjm);

        int orientation = getApplicationContext().getResources().getConfiguration().orientation;
        AtomicInteger jl = new AtomicInteger(),
                pageHome = new AtomicInteger();

        configData = ConfigApp.getInstance();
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
                float brightnessValue = 1.0f;
                switch(sysShare) {
                    case "25%": brightnessValue = 0.25f; break;
                    case "50%": brightnessValue = 0.5f; break;
                    case "75%": brightnessValue = 0.75f; break;
                    case "100%": brightnessValue = 1.0f; break;
                }
                // 应用系统亮度设置
                setBrightnessViaSysFS(brightnessValue);
                LogUtils.e("亮度设置为: " + sysShare);
            });
            dialogForItem.show();

        });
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
                float contrastValue = 1.0f;
                switch(sysShare) {
                    case "25%": contrastValue = 0.25f; break;
                    case "50%": contrastValue = 0.5f; break;
                    case "75%": contrastValue = 0.75f; break;
                    case "100%": contrastValue = 1.0f; break;
                }
                // 应用系统对比度设置
                applySystemContrast(contrastValue);
                LogUtils.e("对比度设置为: " + sysShare);
            });
            dialogForItem.show();

        });

        gzjl.setText("->设置工作距离-当前:" + ConfigDataUtil.findMainResolution(configData).getJuliUrl().substring(1) );
        gzjl.setOnClickListener(v -> {

            DialogForItem dialogForItem = new DialogForItem(mysettings.this);
            dialogForItem.setData(new ArrayList<>() {
                {
                    for (int i = 0; i < configData.getCommonResolutions().size(); i++) {
                        add(configData.getCommonResolutions().get(i).getJuliUrl().substring(1));
                    }
                }
            });
            dialogForItem.setListener(sysShare -> {
                LogUtils.e(sysShare);
                // 假设 orientation 表示当前方向（1=竖屏，其他=横屏）
                for (int i = 0; i < configData.getCommonResolutions().size(); i++) {
                    CommonResolution resolution = configData.getCommonResolutions().get(i);
                    String currentJuliUrl = resolution.getJuliUrl().substring(1); // 例如 "/3.7" -> "3.7"

                    // 关键修改1：提取 Orientations 对象并判空
                    Orientations orientations = resolution.getOrientations();
                    if (orientations == null) {
                        LogUtils.e("配置错误：第" + i + "项的 orientations 为空");
                        continue;
                    }

                    if (currentJuliUrl.equals(sysShare)) {
                        // 匹配到目标分辨率：设置对应方向为 true
                        if (orientation == 1) {
                            // 关键修改2：竖屏方向判空并设置
                            Portrait portrait = orientations.getPortrait();
                            if (portrait != null) {
                                portrait.setHome(true); // 直接设置为 true（无需检查当前值）
                                configData.getCommonResolutions().get(i).getOrientations().setPortrait(portrait);
                            }
                        } else {
                            // 横屏方向判空并设置
                            Portrait landscape = orientations.getLandscape();
                            if (landscape != null) {
                                landscape.setHome(true);
                                configData.getCommonResolutions().get(i).getOrientations().setLandscape(landscape);
                            }
                        }
                    } else {
                        // 未匹配到目标分辨率：仅设置对应方向为 false（避免影响另一方向）
                        if (orientation == 1) {
                            Portrait portrait = orientations.getPortrait();
                            if (portrait != null) {
                                portrait.setHome(false); // 仅竖屏设为 false
                                configData.getCommonResolutions().get(i).getOrientations().setPortrait(portrait);
                            }
                        } else {
                            Portrait landscape = orientations.getLandscape();
                            if (landscape != null) {
                                landscape.setHome(false); // 仅横屏设为 false
                                configData.getCommonResolutions().get(i).getOrientations().setLandscape(landscape);
                            }
                        }
                    }
                }
                ConfigApp.setConfigs(configData);
                // 保存配置
                if (ConfigSaved.saveConfig(this,configData)) {
                    LogUtils.e("保存成功" + configData);
                }else{
                    LogUtils.e("保存失败");
                }
                gzjl.setText("->设置工作距离-当前:" + sysShare);

            } );
            dialogForItem.show();

        });



        szzjm.setText("->设置主界面-当前:"+ ConfigDataUtil.findMainPage(configData).getSubUrl().substring(1));
        szzjm.setOnClickListener(v -> {
            DialogForItem dialogForItem = new DialogForItem(mysettings.this);
            dialogForItem.setData(new ArrayList<>() {
                {
                    for (int i = 0; i < configData.getPages().size(); i++) {
                        add( configData.getPages().get(i).getSubUrl().substring(1));
                    }
                }
            });
            dialogForItem.setListener(sysShare -> {
                LogUtils.e(sysShare);
                // 假设需要设置唯一主页（根据实际需求调整）
                for (int i = 0; i < configData.getPages().size(); i++) {
                    // 关键改进1：判空保护，避免 NPE
                    if (configData.getPages() == null) {
                        LogUtils.e("pages列表未初始化");
                        break;
                    }

                    Page currentPage = configData.getPages().get(i);
                    if (currentPage == null) {
                        LogUtils.e("第" + i + "项Page对象为空，跳过");
                        continue;
                    }

                    String subUrl = currentPage.getSubUrl();
                    // 关键改进2：检查 subUrl 有效性
                    if (subUrl == null || subUrl.isEmpty()) {
                        LogUtils.e("第" + i + "项subUrl为空，跳过");
                        currentPage.setHome(false); // 无效页面设为非主页
                        continue;
                    }

                    // 关键改进3：避免 substring(1) 越界
                    if (subUrl.length() < 1) {
                        LogUtils.e("第" + i + "项subUrl长度不足，跳过");
                        currentPage.setHome(false);
                        continue;
                    }

                    String processedSubUrl = subUrl.substring(1);
                    boolean isMatch = processedSubUrl.equals(sysShare);

                    // 关键改进4：若需唯一主页，匹配后重置其他页面
                    currentPage.setHome(isMatch);
                    configData.getPages().get(i).setHome(isMatch);
                    // 可选：若需严格唯一主页（匹配到第一个后标记并跳出）
                    /*if (isMatch) {
                        LogUtils.d("找到匹配主页：" + subUrl);
                        // 可选：此处可记录匹配索引，后续循环中重置其他页面为 false
                    }*/
                }

                // 保存配置
                if (ConfigSaved.saveConfig(this,configData)) {
                    LogUtils.e("保存成功");
                }else{
                    LogUtils.e("保存失败");
                }
                szzjm.setText("->设置主界面-当前:"+sysShare);
            } );
            dialogForItem.show();

        });



        f(ld);
        f(dbd);
        f(gzjl);
        f(szzjm);
        ld.requestFocus();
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
        ConfigApp.setConfigs(configData);
        setResult(RESULT_OK);
        finish();

    }

    /**
     * 通过sys文件系统设置亮度
     * @param brightness 亮度值(0.0-1.0)
     */
    private void setBrightnessViaSysFS(float brightness) {
        try {
            // 计算实际亮度值(0-100)
            int sysBrightness = (int)(brightness * 100);

            // 直接使用系统权限写入文件
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            os.writeBytes("echo " + sysBrightness + " > /sys/class/disp/disp/attr/enhance_bright\n");
            os.writeBytes("exit\n");
            os.flush();

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                LogUtils.d("通过系统权限设置亮度成功: " + sysBrightness);
            } else {
                LogUtils.e("设置亮度失败，退出码: " + exitCode);
            }
        } catch (Exception e) {
            LogUtils.e("设置亮度失败: " + e.getMessage());
        }finally {
            SharedPreferences prefs = getSharedPreferences("display_settings", MODE_PRIVATE);
            prefs.edit().putFloat("brightness", brightness).apply();
        }
    }
    /**
     * 应用系统对比度设置
     *
     * @param contrast 对比度值，范围为0.0到1.0
     */
    private void applySystemContrast(float contrast) {
        // 检查窗口令牌是否有效 检查窗口是否有效
        if (!isWindowTokenValid() ) {
            return;
        }

        try {
            WindowManager.LayoutParams params = getWindow().getAttributes();
            params.screenBrightness = contrast;
            getWindow().setAttributes(params);

            // 确保视图树已准备好
            View rootView = getWindow().getDecorView().getRootView();
            if (rootView != null && rootView.getBackground() != null) {
                ColorMatrix matrix = new ColorMatrix();
                float scale = contrast * 2.0f;
                float[] array = new float[] {
                        scale, 0, 0, 0, -128*(scale-1),
                        0, scale, 0, 0, -128*(scale-1),
                        0, 0, scale, 0, -128*(scale-1),
                        0, 0, 0, 1, 0
                };
                matrix.set(array);
                rootView.getBackground().setColorFilter(new ColorMatrixColorFilter(matrix));
            }
        } catch (Exception e) {
            LogUtils.e("应用对比度失败: " + e.getMessage());
        }finally {
            SharedPreferences prefs = getSharedPreferences("display_settings", MODE_PRIVATE);
            prefs.edit().putFloat("contrast", contrast).apply();
        }
    }

    private void f(View but){
        but.setFocusable(true);
        but.setFocusableInTouchMode(false);
    }
}

