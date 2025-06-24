package com.truicompany.trui;

import static com.truicompany.trui.controlls.RemoteControlManager.KEY_DOWN;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_LEFT;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_RIGHT;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_UP;
import static com.truicompany.trui.utils.SettingsPermissionUtils.REQUEST_CODE_STORAGE;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.request.RequestOptions;
import com.truicompany.trui.controlls.RemoteControlManager;
import com.truicompany.trui.tools.ConfigLoader;
import com.truicompany.trui.utils.SettingsPermissionUtils;

import com.truicompany.trui.utils.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class MainActivity extends AppCompatActivity implements RemoteControlManager.RemoteControlListener,RemoteControlManager.ExtendedRemoteControlListener{
    // 线程池用于异步图片加载，固定4个线程
    //private final ExecutorService imageLoadExecutor = Executors.newFixedThreadPool(4);

    private Map<String, Object> configMap;
    private RemoteControlManager remoteControlManager;

    // 图片缓存，使用SparseArray优化性能
    //private SparseArray<Drawable> imageCache = new SparseArray<>();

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查并请求所需权限
        // 检查EGL配置
        //checkEglConfig();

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
        //imageCache.clear();
        myrelaLayout = findViewById(R.id.myrelaLayout);
        bigimgs = findViewById(R.id.bigimgs);
        hand = findViewById(R.id.myhands);

        // 加载配置文件（假设 ConfigLoader.loadConfig 返回 Map）
        configMap = ConfigLoader.loadConfig(this);
        if (configMap == null) {
            LogUtils.e("MainActivity", "配置文件加载失败");
            showLimitedToast("配置文件加载失败");
            return;
        }

        ConfigApp.setConfigs(configMap); // 假设 ConfigApp 支持 Map 类型
        // 获取当前屏幕方向
        LogUtils.d("MainActivity", "屏幕方向: " + configMap.get("orientation"));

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
     * 全部坐标（替换为 Map 列表）
     */
    private List<Map<String, Object>> points = new ArrayList<>(); // 关键修改：Point → Map<String, Object>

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

    // 定义线程池，可根据实际情况调整线程数量
    private final ExecutorService imageLoadExecutor = Executors.newFixedThreadPool(4);
    /**
     * 异步加载图片方法
     */
    private void loadImagesAsync() {
        if (configMap == null) {
            LogUtils.e("MainActivity", "configMap 为 null，无法加载图片");
            return;
        }
        // 从 Map 获取主路径
        String bgUrl = ConfigDataUtil.findMainUrl(configMap); // 假设 ConfigDataUtil 已适配 Map 参数
        LogUtils.e("MainActivity", "背景图片路径: " + bgUrl);

        // 从 Map 获取 points 列表（关键修改）
        List<Map<String, Object>> tempPoints = ConfigDataUtil.getMainPoints(configMap, (Integer) configMap.get("orientation")); // 假设返回 Map 列表
        if (tempPoints != null) {
            points.clear();
            points.addAll(tempPoints);
        } else {
            points.clear();
        }


        try {
            maxIndex = points.size() - 1;
        } catch (RuntimeException e) {
            LogUtils.e("MainActivity", "无效的图片配置" + e.getMessage());
            return;
        }

        if (bgUrl == null || points.isEmpty()) {
            LogUtils.e("MainActivity", "无效的图片配置");
            return;
        }
        myrelaLayout.removeAllViews();

        for (int i = 0; i < points.size(); i++) {
            // 从 Map 获取图片路径（关键修改）
            Map<String, Object> pointMap = points.get(i);
            String imgPath = (String) pointMap.get("img"); // 原 point.getImg()
            final String imagePath = bgUrl + imgPath;
            final int position = i;
            File imageFile = new File(Environment.getExternalStorageDirectory(), imagePath);
            // 使用异步线程加载图片
            imageLoadExecutor.execute(() -> {
                try {
                    // 验证图片路径
                    if (imagePath == null || imagePath.isEmpty() || imagePath.endsWith("/")) {
                        LogUtils.e("ImageLoad", "无效的图片路径: " + imagePath);
                        return;
                    }


                    LogUtils.d("ImagePath", "完整路径: " + imageFile.getAbsolutePath());
                    // 检查文件是否存在且是文件(不是目录)
                    if (!imageFile.exists() || !imageFile.isFile()) {
                        LogUtils.e("ImageLoad", "图片文件不存在或是目录: " + imagePath);
                        return;
                    }

                    // 使用 Glide 加载图片
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            ImageView imageView = (ImageView) LayoutInflater.from(this).inflate(R.layout.imgs, myrelaLayout, false).findViewById(R.id.imgs);
                            Glide.with(this)
                                    .load(imageFile)
                                    .apply(new RequestOptions().format(DecodeFormat.PREFER_RGB_565))
                                    .into(imageView);
                            myrelaLayout.addView(imageView);
                        }
                    });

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
        //imageCache.put(position, imageView.getDrawable());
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
    /*private final LruCache<String, Bitmap> memoryCache = new LruCache<String, Bitmap>((int)(Runtime.getRuntime().maxMemory() / 8)) {
        @Override
        protected int sizeOf(String key, Bitmap bitmap) {
            return bitmap.getByteCount();
        }
    };*/

    // 修改后的资源清理方法
    @Override
    protected void onDestroy() {
        super.onDestroy();

        // 清理缓存
        //memoryCache.evictAll();

        // 安全关闭线程池
        if (imageLoadExecutor != null && !imageLoadExecutor.isShutdown()) {
            imageLoadExecutor.shutdownNow();
        }
        /*imageCache.clear();
        // 清理图片资源
        for (int i = 0; i < imageCache.size(); i++) {
            Drawable drawable = imageCache.valueAt(i);
            if (drawable instanceof BitmapDrawable) {
                Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
                if (bitmap != null && !bitmap.isRecycled()) {
                    bitmap.recycle();
                }
            }
        }*/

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
        showLimitedToast("按键值"+event.getKeyCode());
        return remoteControlManager.handleKeyEvent( event.getKeyCode(), event);

    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }


    private Map<String, Object> setCurrentPoint(int currentIndex, int direction) {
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
                // 增加行间跳转限制
                if (currentCol == ConfigDataUtil.rowNum.get(currentRow) - 1 && currentRow == 0) {
                    currentCol = 0; // 首行首列禁止向左跳转
                }
                break;
            case KEY_RIGHT: // 右
                currentCol = (currentCol < ConfigDataUtil.rowNum.get(currentRow) - 1) ? currentCol + 1 : 0;
                // 增加行间跳转限制
                if (currentCol == 0 && currentRow == ConfigDataUtil.rowNum.size() - 1) {
                    currentCol = ConfigDataUtil.rowNum.get(currentRow) - 1; // 末行末列禁止向右跳转
                }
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

        // 关键修改：从 Map 获取坐标属性
        Map<String, Object> newPoint = points.get(newIndex);
        Integer x = (Integer) newPoint.get("x"); // 原 point.getX()
        Integer y = (Integer) newPoint.get("y"); // 原 point.getY()

        LogUtils.d("Navigation", "移动方向: " + direction +
                ", 旧位置: " + currentIndex +
                ", 新位置: " + newIndex +
                ", 行: " + currentRow +
                ", 列: " + currentCol +
                ", 坐标:" + x + "," + y);
        return newPoint; // 返回 Map 对象
    }

    // 关键修改：updateHands 参数调整为 Map
    private void updateHands(Map<String, Object> point) {
        if (point == null || hand == null) return;
        hand.post(() -> {
            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) hand.getLayoutParams();
            Integer x = (Integer) point.get("x"); // 从 Map 获取 x 坐标
            Integer y = (Integer) point.get("y"); // 从 Map 获取 y 坐标
            if (x != null && y != null) { // 坐标值空值保护
                params.leftMargin = x;
                params.topMargin = y;
                hand.setLayoutParams(params);
            }
        });

    }








    @Override
    public void onUpPressed() {
        if (points != null && !points.isEmpty()) {
            Map<String, Object> newPoint = setCurrentPoint(currentIndex, KEY_UP); // 关键修改：接收 Map 类型
            updateHands(newPoint);
        }
        if(bigimgs.getVisibility() == View.VISIBLE){
            // 关键修改：从 Map 获取 clickUrl
            Map<String, Object> currentPoint = points.get(currentIndex);
            String bgUrl = ConfigDataUtil.findMainUrl(configMap); // 假设 ConfigDataUtil 已适配 Map 参数
            LogUtils.e("MainActivity", "背景图片路径: " + bgUrl);
            String clickUrl = (String) currentPoint.get("clickUrl"); // 原 point.getClickUrl()
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + clickUrl);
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
            Map<String, Object> newPoint = setCurrentPoint(currentIndex, KEY_DOWN); // 关键修改：接收 Map 类型
            updateHands(newPoint);
        }
        if(bigimgs.getVisibility() == View.VISIBLE){
            // 关键修改：从 Map 获取 clickUrl
            Map<String, Object> currentPoint = points.get(currentIndex);
            String bgUrl = ConfigDataUtil.findMainUrl(configMap); // 假设 ConfigDataUtil 已适配 Map 参数
            LogUtils.e("MainActivity", "背景图片路径: " + bgUrl);
            String clickUrl = (String) currentPoint.get("clickUrl"); // 原 point.getClickUrl()
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + clickUrl);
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
            Map<String, Object> newPoint = setCurrentPoint(currentIndex, KEY_LEFT); // 关键修改：接收 Map 类型
            updateHands(newPoint);
        }
        if(bigimgs.getVisibility() == View.VISIBLE){
            // 关键修改：从 Map 获取 clickUrl
            Map<String, Object> currentPoint = points.get(currentIndex);
            String bgUrl = ConfigDataUtil.findMainUrl(configMap); // 假设 ConfigDataUtil 已适配 Map 参数
            LogUtils.e("MainActivity", "背景图片路径: " + bgUrl);
            String clickUrl = (String) currentPoint.get("clickUrl"); // 原 point.getClickUrl()
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + clickUrl);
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
            Map<String, Object> newPoint = setCurrentPoint(currentIndex, KEY_RIGHT); // 关键修改：接收 Map 类型
            updateHands(newPoint);
        }

        if(bigimgs.getVisibility() == View.VISIBLE){
            // 关键修改：从 Map 获取 clickUrl
            Map<String, Object> currentPoint = points.get(currentIndex);
            String bgUrl = ConfigDataUtil.findMainUrl(configMap); // 假设 ConfigDataUtil 已适配 Map 参数
            LogUtils.e("MainActivity", "背景图片路径: " + bgUrl);
            String clickUrl = (String) currentPoint.get("clickUrl"); // 原 point.getClickUrl()
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + clickUrl);
            // 添加图片解码选项
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565; // 减少内存使用
            options.inSampleSize = calculateInSampleSize(imageFile); // 计算采样率

            Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            bigimgs.setImageBitmap(bitmap);
        }
    }

    @Override
    public void onBackPressed() {
        if (bigimgs.getVisibility() == View.VISIBLE) {

            loadImagesAsync();
            bigimgs.setVisibility(View.GONE);
        } else {
            super.onBackPressed(); // 执行父类回退逻辑
        }
    }

    @Override
    public void onEnterPressed() {
        if(bigimgs.getVisibility() == View.GONE){
            // 关键修改：从 Map 获取 clickUrl
            Map<String, Object> currentPoint = points.get(currentIndex);
            String bgUrl = ConfigDataUtil.findMainUrl(configMap); // 假设 ConfigDataUtil 已适配 Map 参数
            LogUtils.e("MainActivity", "背景图片路径: " + bgUrl);
            String clickUrl = (String) currentPoint.get("clickUrl"); // 原 point.getClickUrl()
            File imageFile = new File(Environment.getExternalStorageDirectory() + bgUrl + clickUrl);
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
        // 当请求码匹配且结果为"成功"时（原判断 resultCode == 0 是"取消"状态，需修正）
        LogUtils.e("返回监听:requestCode"+requestCode+",,,resultCode"+resultCode);
        if (requestCode == REQUEST_CODE_SETTINGS && resultCode == 0) { // 关键修改：判断 RESULT_OK
            // 重新加载配置（保持原有逻辑）

            loadImagesAsync(); // 重新加载图片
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
        int flags = PendingIntent.FLAG_CANCEL_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, flags);

        AlarmManager mgr = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        mgr.set(AlarmManager.RTC, System.currentTimeMillis() + 100, pendingIntent);
        System.exit(0);
    }

    @Override
    public void onNumberPressed(int number) {
        LogUtils.e("NumberPressed", "Number: " + number);
        Map<String, Object> finPage = ConfigDataUtil.findBtnId(configMap, number);
        String baseUrl = (String) configMap.get("baseUrl");
        String juliUrl = ConfigDataUtil.getMainResolutionJuliUrl(configMap);
        String bgUrl = baseUrl + (String) finPage.get("subUrl") + juliUrl; // 假设 ConfigDataUtil 已适配 Map 参数
        LogUtils.e("MainActivity", "finPage背景图片路径: " + bgUrl);

        // 从 Map 获取 points 列表（关键修改）
        List<Map<String, Object>> tempPoints = ConfigDataUtil.getMainPoints(configMap, (Integer) configMap.get("orientation")); // 假设返回 Map 列表
        if (tempPoints != null) {
            myrelaLayout.removeAllViews();
            points.clear();
            points.addAll(tempPoints);
        } else {
            points.clear();
        }


        try {
            maxIndex = points.size() - 1;
        } catch (RuntimeException e) {
            LogUtils.e("MainActivity", "无效的图片配置" + e.getMessage());
            return;
        }

        if (bgUrl == null || points.isEmpty()) {
            LogUtils.e("MainActivity", "无效的图片配置");
            return;
        }

        for (int i = 0; i < points.size(); i++) {
            // 从 Map 获取图片路径（关键修改）
            Map<String, Object> pointMap = points.get(i);
            String imgPath = (String) pointMap.get("img"); // 原 point.getImg()
            final String imagePath = bgUrl + imgPath;
            final int position = i;
            File imageFile = new File(Environment.getExternalStorageDirectory(), imagePath);
            // 使用线程池执行任务
            imageLoadExecutor.execute(() -> {
                try {
                    // 验证图片路径
                    if (imagePath == null || imagePath.isEmpty() || imagePath.endsWith("/")) {
                        LogUtils.e("ImageLoad", "无效的图片路径: " + imagePath);
                        return;
                    }


                    LogUtils.d("ImagePath", "完整路径: " + imageFile.getAbsolutePath());
                    // 检查文件是否存在且是文件(不是目录)
                    if (!imageFile.exists() || !imageFile.isFile()) {
                        LogUtils.e("ImageLoad", "图片文件不存在或是目录: " + imagePath);
                        return;
                    }

                    // 使用 Glide 加载图片
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            ImageView imageView = (ImageView) LayoutInflater.from(this).inflate(R.layout.imgs, myrelaLayout, false).findViewById(R.id.imgs);
                            Glide.with(this)
                                    .load(imageFile)
                                    .apply(new RequestOptions().format(DecodeFormat.PREFER_RGB_565))
                                    .into(imageView);
                            myrelaLayout.addView(imageView);
                        }
                    });
                } catch (Exception e) {
                    LogUtils.e("ImageLoad", "图片加载错误: " + e.getMessage(), e);
                }
            });
        }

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