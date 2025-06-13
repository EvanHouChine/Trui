package com.truicompany.trui;

import static com.truicompany.trui.controlls.RemoteControlManager.KEY_DOWN;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_LEFT;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_RIGHT;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_UP;
import static com.truicompany.trui.utils.SettingsPermissionUtils.REQUEST_CODE_STORAGE;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ConfigurationInfo;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.LruCache;
import android.util.SparseArray;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.truicompany.trui.model.*;
import com.truicompany.trui.controlls.RemoteControlManager;
import com.truicompany.trui.tools.ConfigLoader;
import com.truicompany.trui.utils.SettingsPermissionUtils;

import com.truicompany.trui.utils.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements RemoteControlManager.RemoteControlListener,RemoteControlManager.ExtendedRemoteControlListener{
    // 线程池用于异步图片加载，固定4个线程
    private final ExecutorService imageLoadExecutor = Executors.newFixedThreadPool(4);

    private RemoteControlManager remoteControlManager;
    // 配置数据对象
    Configs config;
    // 图片缓存，使用SparseArray优化性能
    private SparseArray<Drawable> imageCache = new SparseArray<>();

    // 主布局容器
    private RelativeLayout myrelaLayout;
    // 手指图标视图
    private ImageView hand;

    // Toast显示间隔控制(2秒)
    private static final long TOAST_INTERVAL = 2000;
    //设置返回REQUEST_CODE_SETTINGS
    private static final int REQUEST_CODE_SETTINGS = 1001;
    private static long lastToastTime = 0;
    private ImageView bigimgs;
    Configuration mConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查并请求所需权限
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
        ConfigApp.getInstance();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            SettingsPermissionUtils.checkAndRequestStoragePermission(this);
            SettingsPermissionUtils.checkAndRequestWriteSettingsPermission(this);
            SettingsPermissionUtils.hasWriteSettingsPermission(this);
            SettingsPermissionUtils.hasStoragePermission(this);
        }

        // 初始化视图
        imageCache.clear();
        myrelaLayout = findViewById(R.id.myrelaLayout);
        bigimgs = findViewById(R.id.bigimgs);
        hand = findViewById(R.id.myhands);

        // 加载配置文件
        config = ConfigLoader.loadConfig(this);
        if (config == null) {
            LogUtils.e("MainActivity", "配置文件加载失败");
            showLimitedToast("配置文件加载失败");
            return;
        }

        ConfigApp.setConfigs(config);
        // 获取当前屏幕方向
        mConfiguration = getApplicationContext().getResources().getConfiguration();
        LogUtils.d("MainActivity", "屏幕方向: " + mConfiguration.orientation);

        // 异步加载图片
        loadImagesAsync();
        // 初始化手指位置
        try {
            updateHands(points.get(minIndex));
        }catch (Exception e){
            LogUtils.e("MainActivity", "points错误,坐标不存在" + e.getMessage());
        }

        // 初始化遥控器控制器
        remoteControlManager = new RemoteControlManager(this, this);
        /*Button btn1 = findViewById(R.id.btn1);
        btn1.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, setings.class));
        });*/
    }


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

    String bgUrl;
    /**
     * 异步加载图片方法
     */
    private void loadImagesAsync() {
        bgUrl = ConfigDataUtil.findMainUrl(config);
        LogUtils.e("MainActivity", "背景图片路径: " + bgUrl);
        points = ConfigDataUtil.getMainPoints(config, mConfiguration);
        try {
            maxIndex = points.size() - 1;
        }catch (RuntimeException e) {
            LogUtils.e("MainActivity", "无效的图片配置" + e.getMessage());
            return;
        }


        if (bgUrl == null || points.isEmpty()) {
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

    // 添加计算采样率的方法
    private int calculateInSampleSize(File imageFile) {
        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);

        // 目标尺寸
        final int reqWidth = 1080;
        final int reqHeight = 1920;

        // 原始尺寸
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            // 计算最大的inSampleSize值，保持宽高都大于等于目标尺寸
            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    // 添加红外按键监听方法
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        return remoteControlManager.handleKeyEvent( event.getKeyCode(), event);

    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }

    private Point setCurrentPoint(int currentIndex, int direction) {
        if (ConfigDataUtil.rowNum == null || ConfigDataUtil.rowNum.isEmpty() || points == null || points.isEmpty()) {
            return null; // 返回null而不是直接访问points
        }

        // 计算当前所在行和列
        int currentRow = 0;
        int currentCol = currentIndex;
        int accumulatedPoints = 0;

        // 找到当前所在行
        for (int i = 0; i < ConfigDataUtil.rowNum.size(); i++) {
            if (currentIndex < accumulatedPoints + ConfigDataUtil.rowNum.get(i)) {
                currentRow = i;
                currentCol = currentIndex - accumulatedPoints;
                break;
            }
            accumulatedPoints += ConfigDataUtil.rowNum.get(i);
        }

        // 处理方向移动
        switch (direction) {
            case KEY_UP:    // 上
                currentRow = Math.max(0, currentRow - 1);
                // 保持在同一列或调整到新行的最后一列
                currentCol = Math.min(currentCol, ConfigDataUtil.rowNum.get(currentRow) - 1);
                break;
            case KEY_DOWN:  // 下
                currentRow = Math.min(ConfigDataUtil.rowNum.size() - 1, currentRow + 1);
                // 保持在同一列或调整到新行的最后一列
                currentCol = Math.min(currentCol, ConfigDataUtil.rowNum.get(currentRow) - 1);
                break;
            case KEY_LEFT:  // 左
                currentCol = (currentCol > 0) ? currentCol - 1 : ConfigDataUtil.rowNum.get(currentRow) - 1;
                break;
            case KEY_RIGHT: // 右
                currentCol = (currentCol < ConfigDataUtil.rowNum.get(currentRow) - 1) ? currentCol + 1 : 0;
                break;
        }

        // 计算新索引
        int newIndex = 0;
        for (int i = 0; i < currentRow; i++) {
            newIndex += ConfigDataUtil.rowNum.get(i);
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

    private void updateHands(Point point){
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) hand.getLayoutParams();
        params.leftMargin = point.getX();
        params.topMargin = point.getY();
        hand.setLayoutParams(params);
    }








    @Override
    public void onUpPressed() {
        if (points != null && !points.isEmpty()) {
            Point newPoint = setCurrentPoint(currentIndex, KEY_UP);
            updateHands(newPoint);
        }
        if(bigimgs.getVisibility() == View.VISIBLE){
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + points.get(currentIndex).getClickUrl());
            // 添加图片解码选项
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565; // 减少内存使用
            options.inSampleSize = calculateInSampleSize(imageFile); // 计算采样率

            Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            bigimgs.setImageBitmap(bitmap);


        }
    }

    @Override
    public void onDownPressed() {
        if (points != null && !points.isEmpty()) {
            Point newPoint = setCurrentPoint(currentIndex, KEY_DOWN);
            updateHands(newPoint);
        }
        if(bigimgs.getVisibility() == View.VISIBLE){
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + points.get(currentIndex).getClickUrl());
            // 添加图片解码选项
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565; // 减少内存使用
            options.inSampleSize = calculateInSampleSize(imageFile); // 计算采样率

            Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            bigimgs.setImageBitmap(bitmap);
        }
    }

    @Override
    public void onLeftPressed() {
        if (points != null && !points.isEmpty()) {
            Point newPoint = setCurrentPoint(currentIndex, KEY_LEFT);
            updateHands(newPoint);
        }

        if(bigimgs.getVisibility() == View.VISIBLE){
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + points.get(currentIndex).getClickUrl());
            // 添加图片解码选项
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565; // 减少内存使用
            options.inSampleSize = calculateInSampleSize(imageFile); // 计算采样率


            Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            bigimgs.setImageBitmap(bitmap);
        }
    }

    @Override
    public void onRightPressed() {
        if (points != null && !points.isEmpty()) {
            Point newPoint = setCurrentPoint(currentIndex, KEY_RIGHT);
            updateHands(newPoint);
        }
        if(bigimgs.getVisibility() == View.VISIBLE){
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + points.get(currentIndex).getClickUrl());
            // 添加图片解码选项
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565; // 减少内存使用
            options.inSampleSize = calculateInSampleSize(imageFile); // 计算采样率

            Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            bigimgs.setImageBitmap(bitmap);
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        if(bigimgs.getVisibility() == View.VISIBLE){
            loadImagesAsync();
            bigimgs.setVisibility(View.GONE);

        }
    }

    @Override
    public void onEnterPressed() {
        if(bigimgs.getVisibility() == View.GONE){
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + points.get(currentIndex).getClickUrl());
            // 添加图片解码选项
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565; // 减少内存使用
            options.inSampleSize = calculateInSampleSize(imageFile); // 计算采样率
            Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            bigimgs.setVisibility(View.VISIBLE);
            bigimgs.setImageBitmap(bitmap);

        }
    }

    @Override
    public void onMenuPressed() {
        // 启动Setings Activity时
        if (!isFinishing() && !isDestroyed()) {
            try {
                startActivityForResult(new Intent(this, mysettings.class), REQUEST_CODE_SETTINGS);
            } catch (Exception e) {
                LogUtils.e("启动设置页面失败: " + e.getMessage());
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        LogUtils.e("onActivityResult", "requestCode: " + requestCode + ", resultCode: " + resultCode);
        if (requestCode == REQUEST_CODE_SETTINGS && resultCode == 0) {
            // 重新加载数据
            config = ConfigLoader.loadConfig(this);
            if (config != null) {
                ConfigApp.setConfigs(config);
                loadImagesAsync();
            }
        }
    }

    @Override
    public void onResetPressed() {
        LogUtils.e("onResetPressed");
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("重置配置");
        builder.setMessage("是否重置配置？");
        builder.setPositiveButton("确定", (dialog, which) -> {
                    // 重置配置
                    ConfigLoader.resetConfig(this);
                    // 重启应用
                    restartApp();
                })
                .setNegativeButton("取消", (dialog, which) -> {
                    dialog.dismiss();
                }).setCancelable(false)
                .create()
                .show();
    }

    /**
     * 重启应用
     */
    private void restartApp() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager mgr = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        mgr.set(AlarmManager.RTC, System.currentTimeMillis() + 100, pendingIntent);
        System.exit(0);
    }

    @Override
    public void onNumberPressed(int number) {
        LogUtils.e("NumberPressed", "Number: " + number);
    }

    @Override
    public boolean onCustomKeyPressed(int keyCode) {
        LogUtils.e("CustomKeyPressed", "KeyCode: " + keyCode);
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId);
        if (requestCode == REQUEST_CODE_STORAGE) {
            LogUtils.e("onRequestPermissionsResult: "+grantResults[1]  );

        }
    }
}