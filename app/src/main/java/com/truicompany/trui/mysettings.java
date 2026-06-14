package com.truicompany.trui;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.util.Log;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.alibaba.fastjson.JSONArray;
import com.truicompany.trui.tools.ConfigLoader;
import com.truicompany.trui.tools.ConfigSaved;
import com.truicompany.trui.utils.Config21_5JsonParser;
import com.truicompany.trui.utils.DialogForItem;
import com.truicompany.trui.utils.LogUtils;
import com.truicompany.trui.utils.SettingsPermissionUtils;
import com.truicompany.trui.utils.SharedPreferencesUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import lombok.val;

// 类名遵循 Java 命名规范，首字母大写
public class MySettings extends AppCompatActivity {
    private Map<String, Object> configMap;

    private LinearLayout linear;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.setting);

        SharedPreferencesUtil.init(this);
        // 权限检查与请求
        checkAndRequestPermissions();

        // 设置窗口类型
        //getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION);

        // 获取配置
        configMap = (Map<String, Object>) SharedPreferencesUtil.getData("config", new HashMap<String,Object>());




        // 初始化视图
        initViews();
    }

    private void checkAndRequestPermissions() {
        SettingsPermissionUtils.checkAndRequestAllPermissions(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }
    }
    AbstractList<String> languageOptions = new ArrayList<>();
    private final String[] languageCodes = {"en", "zh"};

    private int selectedLanguageIndex = 0;

    @SuppressLint("SetTextI18n")
    private void initViews() {
        // 初始化语言选项
        languageOptions.add(getString(R.string.language_option_english));
        languageOptions.add(getString(R.string.language_option_chinese));

        //String brightnessValue = (String) SharedPreferencesUtil.getData("brightnessValue", "100%");
        //String contrastValue = (String) SharedPreferencesUtil.getData("contrastValue", "100%");

        String currentLanguage = (String) SharedPreferencesUtil.getData("language", "en");
        setAppLanguage(currentLanguage);
        for (int i = 0; i < languageCodes.length; i++) {
            if (languageCodes[i].equals(currentLanguage)) {
                selectedLanguageIndex = i;
                break;
            }
        }

        //TextView brightnessTv = findViewById(R.id.ld);
        //TextView contrastTv = findViewById(R.id.dbd);
        TextView workDistanceTv = findViewById(R.id.gzjl);
        TextView mainPageTv = findViewById(R.id.szzjm);
        TextView orientationTv = findViewById(R.id.orientationTxt);
        TextView appExit = findViewById(R.id.appExit);
        TextView languageText = findViewById(R.id.language_text);
        TextView inputFile = findViewById(R.id.inputFile);
        linear = findViewById(R.id.linear);

        // 初始化文本
        //brightnessTv.setText( getString(R.string.brightness) + "-" + getString(R.string.current) + brightnessValue);
        //contrastTv.setText(getString(R.string.contrast) + "-" + getString(R.string.current) + contrastValue);
        workDistanceTv.setText(getString(R.string.work_distance) + "-" + getString(R.string.current) + getMainResolutionJuliUrl(configMap));
        mainPageTv.setText(getString(R.string.main_page) + "-" + getString(R.string.current) + getMainPageType());
        orientationTv.setText(getString(R.string.orientation) + "-" + getString(R.string.current) + (getCurrentOrientationValue() == 1 ? getString(R.string.portrait) : getString(R.string.landscape)));
        languageText.setText(getString(R.string.language_option) + "-" + languageOptions.get(selectedLanguageIndex));
        appExit.setText(getString(R.string.app_exit));
        inputFile.setText(getString(R.string.input_file));

//        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) linear.getLayoutParams();
//        //获取屏幕宽度
//        int screenWidth = getResources().getDisplayMetrics().widthPixels;
//        params.weight = getOrientation(configMap) == 1 ?  screenWidth * 0.8f :  screenWidth * 0.5f;
//        linear.setLayoutParams(params);


        // 设置点击监听器
        //setupBrightnessClickListener(brightnessTv);
        //setupContrastClickListener(contrastTv);
        setupWorkDistanceClickListener(workDistanceTv);
        setupMainPageClickListener(mainPageTv);
//        setupOrientationClickListener(orientationTv);
        setupLanguageClickListener(languageText);
        setupAppExitClickListener(appExit);
        setupInputFileClickListener(inputFile);

        // 设置焦点
        setupFocus(/*brightnessTv, contrastTv,*/ workDistanceTv, mainPageTv, orientationTv, appExit,languageText);
        //brightnessTv.requestFocus();
    }

    private void setupInputFileClickListener(TextView inputFile) {
        // 在新线程中执行文件覆盖操作
        inputFile.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.input_file))
                    .setMessage(getString(R.string.input_msg))
                    .setPositiveButton(getString(R.string.confirm), (dialog, which) -> {
                        copyFilesFromUsbToInternalStorage(this);
                    })
                    .setNegativeButton(getString(R.string.cancel), (dialog, which) -> dialog.dismiss())
                    .setCancelable(false)
                    .show();
        });
    }


    private void setupLanguageClickListener(TextView textView) {
        textView.setOnClickListener(v -> {
            // 显示语言选择对话框
            dialog = new DialogForItem(this);
            dialog.setData(getLanguageOptions());
            dialog.setListener(option -> {
                switch (option) {
                    case "English":
                        selectedLanguageIndex = 0;
                        break;
                    case "简体中文":
                        selectedLanguageIndex = 1;
                        break;
                    default:
                        selectedLanguageIndex = 0;
                        break;
                }
                String selectedLanguageCode = languageCodes[selectedLanguageIndex];

                //updateBaseContextLocale(this, selectedLanguageCode);
                setAppLanguage(selectedLanguageCode);

                SharedPreferencesUtil.putData("language", selectedLanguageCode);

                LogUtils.e("系统语言: " + selectedLanguageCode);
                restartApp();
            });
            if (isActivityValid())
                dialog.show();
        });
    }

    private void setAppLanguage(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLocale(locale);
        } else {
            configuration.locale = locale;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            getApplicationContext().createConfigurationContext(configuration);
        } else {
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        String language = (String) SharedPreferencesUtil.getData("language", "en");
        super.attachBaseContext(updateBaseContextLocale(base, language));
    }

    private Context updateBaseContextLocale(Context context, String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return updateResourcesLocale(context, locale);
        }

        return updateResourcesLocaleLegacy(context, locale);
    }

    @SuppressWarnings("deprecation")
    private Context updateResourcesLocaleLegacy(Context context, Locale locale) {
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.locale = locale;
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        return context;
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    private Context updateResourcesLocale(Context context, Locale locale) {
        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(locale);
        return context.createConfigurationContext(configuration);
    }

    private void setupAppExitClickListener(TextView textViews) {
        textViews.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.app_exit))
                    .setMessage(getString(R.string.exit_message))
                    .setPositiveButton(getString(R.string.confirm), (dialog, which) -> {
                        // 获取 ActivityManager 实例
                        ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
                        // 终止当前应用进程
                        activityManager.killBackgroundProcesses(getPackageName());
                        // 关闭当前 Activity 及其任务栈内的所有 Activity
                        finishAffinity();
                    })
                    .setNegativeButton(getString(R.string.cancel), (dialog, which) -> dialog.dismiss())
                    .setCancelable(false)
                    .show();
        });

    }
    DialogForItem dialog;
    private void setupBrightnessClickListener(TextView textView) {
        textView.setOnClickListener(v -> {
            dialog = new DialogForItem(this);
            dialog.setData(getBrightnessOptions());
            dialog.setListener(option -> {
                int brightness = getBrightnessValue(option);
                setBrightnessViaSysFS(brightness);
                textView.setText(getString(R.string.brightness) + option);
                SharedPreferencesUtil.putData("brightnessValue", option);
                LogUtils.e("亮度设置为: " + option);
            });
            if (isActivityValid())
                dialog.show();
        });
    }

    private ArrayList<String> getLanguageOptions() {
        ArrayList<String> options = new ArrayList<>();
        options.add("English");
        options.add("简体中文");
        return options;
    }

    private ArrayList<String> getBrightnessOptions() {
        ArrayList<String> options = new ArrayList<>();
        options.add("25%");
        options.add("50%");
        options.add("75%");
        options.add("100%");
        return options;
    }

    private int getBrightnessValue(String option) {
        return switch (option) {
            case "25%" -> 190;
            case "50%" -> 130;
            case "75%" -> 65;
            case "100%" -> 1;
            default -> 10;
        };
    }

    private void setupContrastClickListener(TextView textView) {
        textView.setOnClickListener(v -> {
            DialogForItem dialog = new DialogForItem(this);
            dialog.setData(getContrastOptions());
            dialog.setListener(option -> {
                int contrast = getContrastValue(option);
                applySystemContrast(contrast);
                textView.setText(getString(R.string.contrast) + option);
                SharedPreferencesUtil.putData("contrastValue", option);
                LogUtils.e("对比度设置为: " + option);
            });
            if (isActivityValid())
                dialog.show();
        });
    }

    private ArrayList<String> getContrastOptions() {
        ArrayList<String> options = new ArrayList<>();
        options.add("25%");
        options.add("50%");
        options.add("75%");
        options.add("100%");
        return options;
    }

    private int getContrastValue(String option) {
        return switch (option) {
            case "25%" -> 25;
            case "50%" -> 50;
            case "75%" -> 75;
            case "100%" -> 100;
            default -> 10;
        };
    }

    private void setupWorkDistanceClickListener(TextView textView) {
        textView.setOnClickListener(v -> {
            DialogForItem dialog = new DialogForItem(this);
            dialog.setData(getResolutionJuliUrlList(configMap));
            dialog.setListener(option -> {
//                updateMainResolution(configMap, option);
                if (Config21_5JsonParser.getInstance().updateWorkMeters(option)) {
                    LogUtils.e("保存成功");
                    textView.setText(getString(R.string.work_distance) + option);
                } else {
                    LogUtils.e("保存失败");
                }
            });
            if (isActivityValid())
                dialog.show();
        });
    }

    private void setupMainPageClickListener(TextView textView) {
        textView.setOnClickListener(v -> {
            DialogForItem dialog = new DialogForItem(this);
            dialog.setData(getPageTypeList(configMap));
            dialog.setListener(option -> {
                Log.e("setupMainPageClickListener", "setupMainPageClickListener: " + option);
                if (Config21_5JsonParser.getInstance().updatePages(option)) {
                    LogUtils.e("保存成功");
                    textView.setText(getString(R.string.main_page) + option);
                } else {
                    LogUtils.e("保存失败");
                }
            });
            if (isActivityValid())
                dialog.show();
        });
    }

//    private void setupOrientationClickListener(TextView textView) {
//        textView.setOnClickListener(v -> {
//            DialogForItem dialog = new DialogForItem(this);
//            dialog.setData(getOrientationOptions());
//            dialog.setListener(option -> {
//                updateOrientation(configMap, option);
//                if (ConfigSaved.saveConfig(this, configMap)) {
//                    LogUtils.e("保存成功");
//                    // 请求修改系统设置权限
//                    if (Settings.System.canWrite(this)) {
//                        if (getString(R.string.portrait).equals(option)) {
//                            try {
//                                // 关闭自动旋转
//                                Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0);
//                                LogUtils.d("自动旋转已关闭");
//                                // 设置为竖屏
//                                Settings.System.putInt(getContentResolver(), Settings.System.USER_ROTATION, Surface.ROTATION_0);
//                                LogUtils.d("已设置为竖屏");
//                            } catch (Exception e) {
//                                LogUtils.e("设置竖屏失败: " + e.getMessage());
//                            }
//                        } else if (getString(R.string.landscape).equals(option)) {
//                            try {
//                                // 关闭自动旋转
//                                Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0);
//                                LogUtils.d("自动旋转已关闭");
//                                // 设置为横屏
//                                Settings.System.putInt(getContentResolver(), Settings.System.USER_ROTATION, Surface.ROTATION_90);
//                                LogUtils.d("已设置为横屏");
//                            } catch (Exception e) {
//                                LogUtils.e("设置横屏失败: " + e.getMessage());
//                            }
//                        }
//                    } else {
//                        // 请求权限
//                        if (isActivityValid()){
//                            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
//                            intent.setData(Uri.parse("package:" + getPackageName()));
//                            startActivity(intent);
//                        }
//
//                    }
//                    if (isActivityValid())
//                        textView.setText(getString(R.string.orientation) + option);
//                }
//            });
//            if (isActivityValid())
//                dialog.show();
//        });
//    }

    private void restartApp() {
        Intent intent = getBaseContext().getPackageManager()
                .getLaunchIntentForPackage(getBaseContext().getPackageName());
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private ArrayList<String> getOrientationOptions() {
        ArrayList<String> options = new ArrayList<>();
        options.add(getString(R.string.portrait));
        options.add(getString(R.string.landscape));
        return options;
    }

    private void setupFocus(TextView... views) {
        for (TextView view : views) {
            view.setFocusable(true);
            view.setFocusableInTouchMode(false);
        }
    }

    private int getOrientation(Map<String, Object> configMap) {
        return (int) configMap.get("orientation");
    }

    private String getMainResolutionJuliUrl(Map<String, Object> configMap) {
//        List<Map<String, Object>> resolutions = (List<Map<String, Object>>) configMap.get("commonResolutions");
//        if (resolutions == null) return "";
//
//        for (Map<String, Object> res : resolutions) {
//            Map<String, Object> orientations = (Map<String, Object>) res.get("orientations");
//            if (orientations == null) continue;
//
//            Map<String, Object> portrait = (Map<String, Object>) orientations.get("portrait");
//            Map<String, Object> landscape = (Map<String, Object>) orientations.get("landscape");
//            if ((portrait != null && Boolean.TRUE.equals(portrait.get("ishome"))) ||
//                    (landscape != null && Boolean.TRUE.equals(landscape.get("ishome")))) {
//                String juliUrl = (String) res.get("juliUrl");
//                return juliUrl != null ? juliUrl.substring(1) : "";
//            }
//        }
        return Config21_5JsonParser.getInstance().getMeters();
    }

    private ArrayList<String> getResolutionJuliUrlList(Map<String, Object> configMap) {
        return Config21_5JsonParser.getInstance().getworkMeters();
    }

    private void updateMainResolution(Map<String, Object> configMap, String targetJuli) {
        int orientation = getApplicationContext().getResources().getConfiguration().orientation;
        List<Map<String, Object>> resolutions = (List<Map<String, Object>>) configMap.get("commonResolutions");
        if (resolutions == null) return;

        for (Map<String, Object> res : resolutions) {
            String juliUrl = (String) res.get("juliUrl");
            String currentJuli = juliUrl != null ? juliUrl.substring(1) : "";
            Map<String, Object> orientations = (Map<String, Object>) res.get("orientations");
            if (orientations == null) continue;

            Map<String, Object> directionMap = (orientation == 1)
                    ? (Map<String, Object>) orientations.get("portrait")
                    : (Map<String, Object>) orientations.get("landscape");

            if (directionMap != null) {
                boolean isTarget = currentJuli.equals(targetJuli);
                directionMap.put("ishome", isTarget);
                orientations.put(orientation == 1 ? "portrait" : "landscape", directionMap);
            }
        }
    }

    private String getMainPageType() {

        return Config21_5JsonParser.getInstance().getMain();
    }

    private ArrayList<String> getPageTypeList(Map<String, Object> configMap) {
        ArrayList<String> list = new ArrayList<>();

        JSONArray pages = Config21_5JsonParser.getInstance().getdir();
        pages.forEach(page -> {
            list.add(page.toString());
        });

        return list;
    }

    private void updateOrientation(Map<String, Object> configMap, String thisOrientation) {
        if (thisOrientation == null) return;
        configMap.put("orientation", Objects.equals(thisOrientation, "竖屏") ? 1 : 2);
    }

    private void updateMainPage(Map<String, Object> configMap, String targetPageType) {
        List<Map<String, Object>> pages = (List<Map<String, Object>>) configMap.get("pages");
        if (pages == null) return;

        for (Map<String, Object> page : pages) {
            String pageType = (String) page.get("pageType");
            String currentType = pageType != null ? pageType : "";
            boolean isTarget = currentType.equals(targetPageType);
            page.put("ishome", isTarget);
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
        if (!isFinishing() && !isDestroyed()) {
            getWindow().getDecorView().setFocusable(true);
            getWindow().getDecorView().setFocusableInTouchMode(true);
            getWindow().getDecorView().requestFocus();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        getWindow().getDecorView().setFocusable(false);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        setResult(RESULT_OK);
        finish();
    }

    private void setBrightnessViaSysFS(int brightness) {
        try {
            if (!Settings.System.canWrite(this)) {
                LogUtils.e("无修改系统亮度权限");
                return;
            }

            int systemBrightness = (int) (brightness * 2.55f);
            Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS,
                    systemBrightness);

            LogUtils.d("系统亮度设置成功: " + brightness + "%（对应系统值: " + systemBrightness + "）");
        } catch (Exception e) {
            LogUtils.e("设置亮度失败: " + e.getMessage());
        } finally {
            SharedPreferencesUtil.putData("brightness", brightness);
        }
    }

    private void applySystemContrast(int contrast) {
        if (!isWindowTokenValid()) {
            return;
        }

        try {
            View rootView = getWindow().getDecorView().getRootView();
            if (rootView != null && rootView.getBackground() != null) {
                ColorMatrix matrix = new ColorMatrix();
                float contrastScale = 0.5f + (contrast / 100.0f) * 1.5f;
                float[] contrastArray = new float[] {
                        contrastScale, 0, 0, 0, -128 * (contrastScale - 1),
                        0, contrastScale, 0, 0, -128 * (contrastScale - 1),
                        0, 0, contrastScale, 0, -128 * (contrastScale - 1),
                        0, 0, 0, 1, 0
                };
                matrix.set(contrastArray);
                rootView.getBackground().setColorFilter(new ColorMatrixColorFilter(matrix));
            }
        } catch (Exception e) {
            LogUtils.e("应用对比度失败: " + e.getMessage());
        } finally {
            SharedPreferencesUtil.putData("contrast", contrast);
        }
    }

    private int getCurrentOrientationValue() {
        return getResources().getConfiguration().orientation;
    }

    private boolean isActivityValid() {
        return !isFinishing() && !isDestroyed();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if (Settings.System.canWrite(this)) {
                // 权限已授予，重新执行设置操作
                // 这里可根据之前选择的方向重新设置
            } else {
                LogUtils.e("用户未授予修改系统设置权限");
            }
        }
    }



    //从USB中获取trui目录下的所有文件复制并覆盖到内部存储的/sdcard/android/data/com.truicompany.trui/files/trui目录下
    private static final String TAG = "FileCopier";
    private Handler handler = new Handler(Looper.getMainLooper());
    private static final String USB_TRUI_DIR = "/path/to/usb/trui"; // USB中的trui目录路径
    private static final String INTERNAL_TRUI_DIR = Environment.getExternalStorageDirectory().getAbsolutePath() + "/Android/data/com.truicompany.trui/files/trui";


    @SuppressLint("StaticFieldLeak")
    public void copyFilesFromUsbToInternalStorage(Context context) {
        // 创建进度对话框
        final ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setTitle("复制文件");
        progressDialog.setMessage("正在复制文件...");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.setMax(100);
        progressDialog.show();

        // 使用AsyncTask在后台执行复制操作
        new AsyncTask<Void, Integer, Void>() {
            private int totalFiles = 0;
            private int copiedFiles = 0;

            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                // 计算总文件数
                totalFiles = countFilesInDirectory(new File(USB_TRUI_DIR));
            }

            @Override
            protected Void doInBackground(Void... voids) {
                copyDirectory(new File(USB_TRUI_DIR), new File(INTERNAL_TRUI_DIR));
                return null;
            }

            @Override
            protected void onProgressUpdate(Integer... values) {
                super.onProgressUpdate(values);
                progressDialog.setProgress(values[0]);
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);
                progressDialog.dismiss();
                Toast.makeText(context, "文件复制完成", Toast.LENGTH_SHORT).show();
            }

            private void copyDirectory(File sourceDir, File destDir) {
                if (!destDir.exists()) {
                    destDir.mkdirs();
                }

                File[] files = sourceDir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isDirectory()) {
                            copyDirectory(file, new File(destDir, file.getName()));
                        } else {
                            copyFile(file, new File(destDir, file.getName()));
                            copiedFiles++;
                            int progress = (int) ((copiedFiles * 100.0) / totalFiles);
                            onProgressUpdate(progress);
                        }
                    }
                }
            }

            private void copyFile(File sourceFile, File destFile) {
                try (FileInputStream in = new FileInputStream(sourceFile);
                     FileOutputStream out = new FileOutputStream(destFile)) {
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = in.read(buffer)) > 0) {
                        out.write(buffer, 0, length);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            private int countFilesInDirectory(File dir) {
                int count = 0;
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isDirectory()) {
                            count += countFilesInDirectory(file);
                        } else {
                            count++;
                        }
                    }
                }
                return count;
            }
        }.execute();
    }
}