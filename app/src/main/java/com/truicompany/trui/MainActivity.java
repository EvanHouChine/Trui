package com.truicompany.trui;

import static com.truicompany.trui.utils.SettingsPermissionUtils.REQUEST_CODE_STORAGE;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ConfigurationInfo;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.ConsumerIrManager;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLDisplay;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.LruCache;
import android.util.SparseArray;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.truicompany.trui.config.ConfigData;
import com.truicompany.trui.config.Page;
import com.truicompany.trui.config.Portrait;
import com.truicompany.trui.config.Resolution;
import com.truicompany.trui.tools.ConfigLoader;
import com.truicompany.trui.utils.SettingsPermissionUtils;
import com.truicompany.trui.config.Point;
import com.truicompany.trui.utils.*;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    // 线程池用于异步图片加载，固定4个线程
    private final ExecutorService imageLoadExecutor = Executors.newFixedThreadPool(4);

    // 配置数据对象
    ConfigData config;
    // 图片缓存，使用SparseArray优化性能
    private SparseArray<Drawable> imageCache = new SparseArray<>();

    // 主布局容器
    private RelativeLayout myrelaLayout;
    // 手指图标视图
    private ImageView hand;

    // Toast显示间隔控制(2秒)
    private static final long TOAST_INTERVAL = 2000;
    private static long lastToastTime = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查并请求所需权限
        checkAndRequestPermissions();

        // 检查EGL配置
        //checkEglConfig();

        // 检查Vulkan版本支持情况
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
            ConfigurationInfo configInfo = activityManager.getDeviceConfigurationInfo();
            int vulkanVersion = configInfo.reqGlEsVersion;

            // 判断Vulkan版本是否支持1.3.211
            if (vulkanVersion >= 0x4211000) {
                LogUtils.d("Vulkan", "设备支持Vulkan 1.3.211");
            } else {
                LogUtils.w("Vulkan", "设备Vulkan版本较低: " + Integer.toHexString(vulkanVersion));
            }
        }

        // 设置布局
        setContentView(R.layout.activity_main2);
        // 初始化视图
        myrelaLayout = findViewById(R.id.myrelaLayout);
        hand = findViewById(R.id.myhands);

        // 加载配置文件
        config = ConfigLoader.loadConfig(this);
        if (config == null) {
            LogUtils.e("MainActivity", "配置文件加载失败");
            showLimitedToast("配置文件加载失败");
            return;
        }

        // 获取当前屏幕方向
        Configuration mConfiguration = getApplicationContext().getResources().getConfiguration();
        LogUtils.d("MainActivity", "屏幕方向: " + mConfiguration.orientation);

        // 异步加载图片
        loadImagesAsync();

        // 初始化手指位置
        updateHands(points.get(minIndex));
    }

    /**
     * 记录的行数
     */
    List<Integer> rowNum;
    /**
     * 全部坐标
     */
    List<Point> points;
    /**
     * 当前坐标
     */
    int currentIndex = 0;
    /**
     * 最大坐标
     */
    int maxIndex;
    /**
     * 最小坐标
     */
    int minIndex = 0;
    /**
     * 异步加载图片方法
     */
    private void loadImagesAsync() {
        String bgUrl = findMainUrl(config);
        points = getMainPoints(config);
        maxIndex = points.size() - 1;

        if (bgUrl == null || points == null || points.isEmpty()) {
            LogUtils.e("MainActivity", "无效的图片配置");
            return;
        }

        for (int i = 0; i < Math.min(points.size(), 20); i++) {
            final String imagePath = bgUrl + points.get(i).getImg();
            final int position = i;

            imageLoadExecutor.execute(() -> {
                try {
                    // 验证图片路径
                    if (imagePath == null || imagePath.isEmpty() || imagePath.endsWith("/")) {
                        LogUtils.e("ImageLoad", "无效的图片路径: " + imagePath);
                        return;
                    }

                    File imageFile = new File("/storage/emulated/0", imagePath);

                    // 检查文件是否存在且是文件(不是目录)
                    if (!imageFile.exists() || !imageFile.isFile()) {
                        LogUtils.e("ImageLoad", "图片文件不存在或是目录: " + imagePath);
                        return;
                    }

                    // 添加图片解码选项
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inPreferredConfig = Bitmap.Config.RGB_565; // 减少内存使用

                    Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);

                    if (bitmap != null) {
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                addImageToLayout(bitmap, position);
                            }
                        });
                    } else {
                        LogUtils.e("ImageLoad", "解码失败: " + imagePath);
                    }
                } catch (Exception e) {
                    LogUtils.e("ImageLoad", "图片加载错误: " + e.getMessage(), e);
                }
            });
        }
    }

    /**
     * 将图片添加到布局中
     * @param bitmap 要添加的位图
     * @param position 图片位置索引
     */
    private void addImageToLayout(Bitmap bitmap, int position) {
        // 从布局文件创建视图
        View view = LayoutInflater.from(this).inflate(R.layout.imgs, myrelaLayout, false);
        ImageView imageView = view.findViewById(R.id.imgs);
        imageView.setImageBitmap(bitmap);
        myrelaLayout.addView(view);

        // 缓存图片Drawable对象
        imageCache.put(position, imageView.getDrawable());
    }

    private void checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (!SettingsPermissionUtils.hasStoragePermission(this)) {
                ActivityCompat.requestPermissions(this,
                        new String[]{
                                Manifest.permission.READ_EXTERNAL_STORAGE,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE
                        },
                        REQUEST_CODE_STORAGE);
                return; // 等待权限回调
            }
        }
        // 请求修改系统设置权限
        SettingsPermissionUtils.checkAndRequestWriteSettingsPermission(this);
        // 请求存储权限
        SettingsPermissionUtils.checkAndRequestStoragePermission(this);
    }

    // 在类中添加
    private void checkEglConfig() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            try {
                EGLDisplay display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
                EGL14.eglInitialize(display, null, 0, null, 0);

                int[] attribList = {
                        EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                        EGL14.EGL_SURFACE_TYPE, EGL14.EGL_WINDOW_BIT,
                        EGL14.EGL_RED_SIZE, 8,
                        EGL14.EGL_GREEN_SIZE, 8,
                        EGL14.EGL_BLUE_SIZE, 8,
                        EGL14.EGL_ALPHA_SIZE, 8,
                        EGL14.EGL_NONE
                };

                EGLConfig[] configs = new EGLConfig[1];
                int[] numConfigs = new int[1];
                EGL14.eglChooseConfig(display, attribList, 0, configs, 0, 1, numConfigs, 0);

                if (numConfigs[0] == 0) {
                    LogUtils.w("EGLConfig", "Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED");
                }
                EGL14.eglTerminate(display);
            } catch (Exception e) {
                LogUtils.e("EGLConfig", "EGL config check failed", e);
            }
        }
    }

    // 替换所有Toast.makeText()调用为这个方法
    private void showLimitedToast(String message) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastToastTime > TOAST_INTERVAL) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            lastToastTime = currentTime;
        }
    }

    // 在类中添加内存缓存
    private final LruCache<String, Bitmap> memoryCache = new LruCache<String, Bitmap>((int)(Runtime.getRuntime().maxMemory() / 8)) {
        @Override
        protected int sizeOf(String key, Bitmap bitmap) {
            return bitmap.getByteCount();
        }
    };

    // 修改后的资源清理方法
    @Override
    protected void onDestroy() {
        super.onDestroy();

        // 清理缓存
        memoryCache.evictAll();

        // 安全关闭线程池
        if (imageLoadExecutor != null && !imageLoadExecutor.isShutdown()) {
            imageLoadExecutor.shutdownNow();
        }

        // 清理图片资源
        for (int i = 0; i < imageCache.size(); i++) {
            Drawable drawable = imageCache.valueAt(i);
            if (drawable instanceof BitmapDrawable) {
                Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
                if (bitmap != null && !bitmap.isRecycled()) {
                    bitmap.recycle();
                }
            }
        }
        imageCache.clear();
    }

    // 在类中添加常量定义
    private static final int KEY_UP = 19;    // KeyEvent.KEYCODE_DPAD_UP
    private static final int KEY_DOWN = 20;  // KeyEvent.KEYCODE_DPAD_DOWN
    private static final int KEY_LEFT = 21;  // KeyEvent.KEYCODE_DPAD_LEFT
    private static final int KEY_RIGHT = 22; // KeyEvent.KEYCODE_DPAD_RIGHT

    // 添加红外按键监听方法
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {

        int keyCode = event.getKeyCode();
        if (event.getAction() == KeyEvent.ACTION_UP) {
            switch (keyCode) {
                case KEY_UP:
                    handleUpKey();
                    return true;
                case KEY_DOWN:
                    handleDownKey();
                    return true;
                case KEY_LEFT:
                    handleLeftKey();
                    return true;
                case KEY_RIGHT:
                    handleRightKey();
                    return true;
                default:
                    showLimitedToast("红外按键值: " + keyCode);
                    return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private Point setCurrentPoint(int currentIndex, int direction) {
        if (rowNum == null || rowNum.isEmpty() || points == null || points.isEmpty()) {
            return null; // 返回null而不是直接访问points
        }

        // 计算当前所在行和列
        int currentRow = 0;
        int currentCol = currentIndex;
        int accumulatedPoints = 0;

        // 找到当前所在行
        for (int i = 0; i < rowNum.size(); i++) {
            if (currentIndex < accumulatedPoints + rowNum.get(i)) {
                currentRow = i;
                currentCol = currentIndex - accumulatedPoints;
                break;
            }
            accumulatedPoints += rowNum.get(i);
        }

        // 处理方向移动
        switch (direction) {
            case KEY_UP:    // 上
                currentRow = Math.max(0, currentRow - 1);
                // 保持在同一列或调整到新行的最后一列
                currentCol = Math.min(currentCol, rowNum.get(currentRow) - 1);
                break;
            case KEY_DOWN:  // 下
                currentRow = Math.min(rowNum.size() - 1, currentRow + 1);
                // 保持在同一列或调整到新行的最后一列
                currentCol = Math.min(currentCol, rowNum.get(currentRow) - 1);
                break;
            case KEY_LEFT:  // 左
                currentCol = (currentCol > 0) ? currentCol - 1 : rowNum.get(currentRow) - 1;
                break;
            case KEY_RIGHT: // 右
                currentCol = (currentCol < rowNum.get(currentRow) - 1) ? currentCol + 1 : 0;
                break;
        }

        // 计算新索引
        int newIndex = 0;
        for (int i = 0; i < currentRow; i++) {
            newIndex += rowNum.get(i);
        }
        newIndex += currentCol;

        // 确保索引有效
        newIndex = Math.min(newIndex, points.size() - 1);


        // 添加安全校验
        if (newIndex < 0 || newIndex >= points.size()) {
            return null;
        }

        this.currentIndex = newIndex;

        LogUtils.d("Navigation", "移动方向: " + direction +
                ", 旧位置: " + currentIndex +
                ", 新位置: " + newIndex +
                ", 行: " + currentRow +
                ", 列: " + currentCol +
                ", 坐标:" + points.get(newIndex).getX() + "," + points.get(newIndex).getY());

        return points.get(newIndex);
    }

    private void handleUpKey() {
        if (points != null && !points.isEmpty()) {
            Point newPoint = setCurrentPoint(currentIndex, KEY_UP);
            updateHands(newPoint);
        }
    }

    private void handleDownKey() {
        if (points != null && !points.isEmpty()) {
            Point newPoint = setCurrentPoint(currentIndex, KEY_DOWN);
            updateHands(newPoint);
        }
    }

    private void handleLeftKey() {
        if (points != null && !points.isEmpty()) {
            Point newPoint = setCurrentPoint(currentIndex, KEY_LEFT);
            updateHands(newPoint);
        }
    }

    private void handleRightKey() {
        if (points != null && !points.isEmpty()) {
            Point newPoint = setCurrentPoint(currentIndex, KEY_RIGHT);
            updateHands(newPoint);
        }
    }

    private void updateHands(Point point){
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) hand.getLayoutParams();
        params.leftMargin = point.getX();
        params.topMargin = point.getY();
        hand.setLayoutParams(params);
    }

    /**
     * 获取isMain=true对应的points列表
     */
    public List<Point> getMainPoints(ConfigData config) {
        if (config == null) {
            return null;
        }

        // 1. 先在pages中查找isMain=true的页面
        for (Page page : config.getPages()) {
            if (page.isMain()) {
                // 获取对应的juliUrl的points
                return findPointsForPage(config, page.getPageType());
            }
        }

        // 2. 如果在pages中没找到，再在commonResolutions中查找
        /*for (Resolution resolution : config.getCommonResolutions()) {
            if (resolution.getOrientations().getPortrait().isMain()) {
                return resolution.getOrientations().getPortrait().getPoints();
            }
        }*/

        return null; // 如果没有找到任何isMain=true的配置
    }


    // 辅助方法：根据pageType查找对应的points
    private List<Point> findPointsForPage(ConfigData config, String pageType) {
        for (Resolution resolution : config.getCommonResolutions()) {
            if (resolution.getJuliUrl().contains(pageType.substring(0, 1))) {
                rowNum = resolution.getOrientations().getPortrait().getRowNum();
                return resolution.getOrientations().getPortrait().getPoints();
            }
        }
        return null;
    }

    /**
     * 查找isMain=true的完整路径
     */
    public String findMainUrl(ConfigData config) {
        if (config == null) {
            return null;
        }

        // 1. 先在pages中查找isMain=true的页面
        for (Page page : config.getPages()) {
            if (page.isMain()) {
                // 获取对应的juliUrl
                String juliUrl = findJuliUrlForPage(config, page.getPageType());
                return config.getBaseUrl() + juliUrl;
            }
        }

        // 2. 如果在pages中没找到，再在commonResolutions中查找
        /*for (Resolution resolution : config.getCommonResolutions()) {
            if (resolution.getOrientations().getPortrait().isMain()) {
                return config.getBaseUrl() + resolution.getJuliUrl() + "/portrait";
            }
        }*/

        return null; // 如果没有找到任何isMain=true的配置
    }

    // 辅助方法：根据pageType查找对应的juliUrl
    private String findJuliUrlForPage(ConfigData config, String pageType) {
        for (Resolution resolution : config.getCommonResolutions()) {
            if (resolution.getJuliUrl().contains(pageType.substring(0, 1))) {
                return resolution.getJuliUrl();
            }
        }
        return "";
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SettingsPermissionUtils.REQUEST_CODE_WRITE_SETTINGS) {
            if (SettingsPermissionUtils.hasWriteSettingsPermission(this)) {
                // 已获取修改系统设置权限
                LogUtils.d("已获取修改系统设置权限");
                showLimitedToast("已获取修改系统设置权限");
            } else {
                // 未获取修改系统设置权限
                LogUtils.d("未获取修改系统设置权限");
                showLimitedToast("未获取修改系统设置权限");
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CODE_STORAGE) {
            if (SettingsPermissionUtils.hasStoragePermission(this)) {
                // 已获取存储权限
                LogUtils.d("已获取存储权限");

            } else {
                // 未获取存储权限
                LogUtils.d("未获取存储权限");
            }
        }
    }

}