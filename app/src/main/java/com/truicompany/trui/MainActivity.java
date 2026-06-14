package com.truicompany.trui;

import static com.truicompany.trui.controlls.RemoteControlManager.KEY_DOWN;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_LEFT;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_RIGHT;
import static com.truicompany.trui.controlls.RemoteControlManager.KEY_UP;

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
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.truicompany.trui.controlls.RemoteControlManager;
import com.truicompany.trui.tools.ConfigLoader;
import com.truicompany.trui.utils.ConfigDataUtil;
import com.truicompany.trui.utils.LogUtils;
import com.truicompany.trui.utils.SettingsPermissionUtils;
import com.truicompany.trui.utils.SharedPreferencesUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * MainActivity 是应用的主活动类，负责初始化界面、加载配置、处理图片加载以及遥控器事件。
 * 实现了 RemoteControlManager.RemoteControlListener 和 RemoteControlManager.ExtendedRemoteControlListener 接口，
 * 用于处理遥控器的按键事件。
 */
public class MainActivity extends AppCompatActivity implements RemoteControlManager.RemoteControlListener, RemoteControlManager.ExtendedRemoteControlListener {
    private static final long TOAST_INTERVAL = 2000;
    private static final int REQUEST_CODE_SETTINGS = 1001;
    private static long lastToastTime = 0;

    private Map<String, Object> configMap;
    private RemoteControlManager remoteControlManager;
    private RelativeLayout myrelaLayout;
    private ImageView hand;
    private ImageView bigimgs;
    private List<Map<String, Object>> points = new ArrayList<>();
    private int currentIndex = 0;
    private int maxIndex;
    private int minIndex = 0;

    /**
     * Activity 创建时调用的方法，负责初始化界面、加载配置、请求权限等操作。
     *
     * @param savedInstanceState 保存的实例状态，如果 Activity 被重新创建，该参数会包含之前保存的状态信息。
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);
        // 获取 ConfigApp 实例
        SharedPreferencesUtil.init(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // 请求必要的权限
            requestPermissions();
        }

        // 初始化界面视图
        initViews();
        // 加载配置文件
        loadConfig();
        // 异步加载图片
        loadImagesAsync();
        // 初始化手型图标位置
        initHandPosition();
        // 初始化遥控器控制
        initRemoteControl();
    }

    /**
     * 请求必要的权限，包括存储权限和设置权限。
     */
    private void requestPermissions() {
        SettingsPermissionUtils.checkAndRequestAllPermissions(this);
    }

    /**
     * 初始化界面视图，通过 findViewById 获取布局中的控件。
     */
    private void initViews() {
        myrelaLayout = findViewById(R.id.myrelaLayout);
        bigimgs = findViewById(R.id.bigimgs);
        hand = findViewById(R.id.myhands);
    }

    /**
     * 加载配置文件，从 ConfigLoader 中获取配置信息，并进行相应处理。
     */
    private void loadConfig() {
        LogUtils.d("MainActivity", "屏幕方向: " + getCurrentOrientationValue());
        configMap = ConfigLoader.loadConfig(this);
        if (configMap == null) {
            LogUtils.e("MainActivity", "配置文件加载失败");
            showLimitedToast("配置文件加载失败");
            return;
        }
        // 设置全局配置
        SharedPreferencesUtil.putData("config", configMap);

    }

    /**
     * 初始化手型图标位置，根据 points 列表中的第一个元素更新手型图标的位置。
     */
    private void initHandPosition() {
        try {
            updateHands(points.get(minIndex));
        } catch (Exception e) {
            LogUtils.e("MainActivity", "points错误,坐标不存在" + e.getMessage());
        }
    }

    /**
     * 初始化遥控器控制，创建 RemoteControlManager 实例。
     */
    private void initRemoteControl() {
        remoteControlManager = new RemoteControlManager(this);
    }

    /**
     * 异步加载图片，根据配置信息获取图片路径，检查图片有效性，并在 UI 线程中加载图片。
     */
    private void loadImagesAsync() {
        if (configMap == null) {
            LogUtils.e("MainActivity", "configMap 为 null，无法加载图片");
            return;
        }
        // 从配置中获取背景图片路径
        String bgUrl = ConfigDataUtil.findMainUrl(configMap);
        LogUtils.e("MainActivity", "背景图片路径: " + bgUrl + " 方向：" + getCurrentOrientationValue());

        // 从配置中获取主界面的图片点信息
        List<Map<String, Object>> tempPoints = ConfigDataUtil.getMainPoints(configMap, getCurrentOrientationValue() );
        points.clear();
        if (tempPoints != null) {
            points.addAll(tempPoints);
        }

        try {
            // 计算最大索引
            maxIndex = points.size() - 1;
        } catch (RuntimeException e) {
            LogUtils.e("MainActivity", "无效的图片配置" + e.getMessage());
            return;
        }

        if (bgUrl == null || points.isEmpty()) {
            LogUtils.e("MainActivity", "无效的图片配置");
            return;
        }
        // 移除布局中的所有子视图
        myrelaLayout.removeAllViews();

        List<File> validImageFiles = new ArrayList<>();

        for (int i = 0; i < points.size(); i++) {
            Map<String, Object> pointMap = points.get(i);
            // 获取图片路径
            String imgPath = (String) pointMap.get("img");
            String imagePath = bgUrl + imgPath;
            File imageFile = new File(getExternalFilesDir(null), imagePath);

            if (isValidImagePath(imagePath, imageFile)) {
                validImageFiles.add(imageFile);
            }
        }

        // 在 UI 线程中加载图片
        loadImagesInUiThread(validImageFiles);
    }

    /**
     * 检查图片路径是否有效，包括路径是否为空、文件是否存在等。
     *
     * @param imagePath 图片的相对路径
     * @param imageFile 图片文件对象
     * @return 如果路径有效返回 true，否则返回 false
     */
    private boolean isValidImagePath(String imagePath, File imageFile) {
        if (imagePath.isEmpty() || imagePath.endsWith("/")) {
            LogUtils.e("ImageLoad", "无效的图片路径: " + imagePath);
            return false;
        }
        //LogUtils.d("ImagePath", "完整路径: " + imageFile.getAbsolutePath());
        if (!imageFile.exists() || !imageFile.isFile()) {
            LogUtils.e("ImageLoad", "图片文件不存在或是目录: " + imagePath);
            return false;
        }
        return true;
    }

    /**
     * 在 UI 线程中加载图片，将有效的图片文件解码为 Bitmap 并添加到布局中。
     *
     * @param validImageFiles 有效的图片文件列表
     */
    private void loadImagesInUiThread(List<File> validImageFiles) {
        //runOnUiThread(() -> {
        if (!isFinishing() && !isDestroyed()) {
            for (int i = 0; i < validImageFiles.size(); i++) {
                File imageFile = validImageFiles.get(i);

                // 添加图片解码选项
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inPreferredConfig = Bitmap.Config.RGB_565;
                options.inSampleSize = calculateInSampleSize(imageFile);

                // 解码图片文件为 Bitmap
                Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);

                // 将图片添加到布局中
                addImageToLayout(bitmap);

                //myrelaLayout.addView(imageView);
            }
        }
        //});
    }

    /**
     * 将 Bitmap 图片添加到布局中，通过加载布局文件并设置 ImageView 的图片。
     *
     * @param bitmap   要显示的 Bitmap 图片
     */
    private void addImageToLayout(Bitmap bitmap) {
        View view = LayoutInflater.from(this).inflate(R.layout.imgs, myrelaLayout, false);
        ImageView imageView = view.findViewById(R.id.imgs);
        imageView.setImageBitmap(bitmap);
        myrelaLayout.addView(view);
    }

    /**
     * 显示有限制的 Toast 消息，避免短时间内多次显示 Toast。
     *
     * @param message 要显示的消息内容
     */
    private void showLimitedToast(String message) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastToastTime > TOAST_INTERVAL) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            lastToastTime = currentTime;
        }
    }

    /**
     * Activity 销毁时调用的方法。
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    /**
     * 计算图片的采样率，根据图片的原始尺寸和目标尺寸进行计算。
     *
     * @param imageFile 图片文件对象
     * @return 计算得到的采样率
     */
    private int calculateInSampleSize(File imageFile) {
        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        // 仅解码图片边界信息
        BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);

        final int reqWidth = 1080;
        final int reqHeight = 1920;
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    /**
     * 分发按键事件，将事件传递给 RemoteControlManager 处理。
     *
     * @param event 按键事件对象
     * @return 如果事件被处理返回 true，否则返回 false
     */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        return remoteControlManager.handleKeyEvent(event.getKeyCode(), event);
    }

    /**
     * 根据当前索引和方向计算新的点信息，处理遥控器按键事件对应的位置变化。
     *
     * @param currentIndex 当前的索引
     * @param direction    方向，如 KEY_UP、KEY_DOWN 等
     * @return 新的点信息，如果无效则返回 null
     */
    private Map<String, Object> setCurrentPoint(int currentIndex, int direction) {
        if (ConfigDataUtil.rowNum == null || ConfigDataUtil.rowNum.isEmpty() || points == null || points.isEmpty()) {
            return null;
        }
        int currentRow = 0;
        int currentCol = currentIndex;
        int accumulatedPoints = 0;

        for (int i = 0; i < ConfigDataUtil.rowNum.size(); i++) {
            if (currentIndex < accumulatedPoints + ConfigDataUtil.rowNum.get(i)) {
                currentRow = i;
                currentCol = currentIndex - accumulatedPoints;
                break;
            }
            accumulatedPoints += ConfigDataUtil.rowNum.get(i);
        }

        switch (direction) {
            case KEY_UP:
                currentRow = Math.max(0, currentRow - 1);
                currentCol = Math.min(currentCol, ConfigDataUtil.rowNum.get(currentRow) - 1);
                break;
            case KEY_DOWN:
                currentRow = Math.min(ConfigDataUtil.rowNum.size() - 1, currentRow + 1);
                currentCol = Math.min(currentCol, ConfigDataUtil.rowNum.get(currentRow) - 1);
                break;
            case KEY_LEFT:
                currentCol = (currentCol > 0) ? currentCol - 1 : ConfigDataUtil.rowNum.get(currentRow) - 1;
                if (currentCol == ConfigDataUtil.rowNum.get(currentRow) - 1 && currentRow == 0) {
                    currentCol = 0;
                }
                break;
            case KEY_RIGHT:
                currentCol = (currentCol < ConfigDataUtil.rowNum.get(currentRow) - 1) ? currentCol + 1 : 0;
                if (currentCol == 0 && currentRow == ConfigDataUtil.rowNum.size() - 1) {
                    currentCol = ConfigDataUtil.rowNum.get(currentRow) - 1;
                }
                break;
        }

        int newIndex = 0;
        for (int i = 0; i < currentRow; i++) {
            newIndex += ConfigDataUtil.rowNum.get(i);
        }
        newIndex += currentCol;
        newIndex = Math.min(newIndex, points.size() - 1);

        if (newIndex < 0 || newIndex >= points.size()) {
            return null;
        }

        this.currentIndex = newIndex;
        return points.get(newIndex);
    }

    /**
     * 更新手型图标的位置，根据传入的点信息设置手型图标的边距。
     *
     * @param point 包含位置信息的点对象
     */
    private void updateHands(Map<String, Object> point) {
        if (point == null || hand == null) return;
        hand.post(() -> {
            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) hand.getLayoutParams();
            Integer x = (Integer) point.get("x");
            Integer y = (Integer) point.get("y");
            if (x != null && y != null) {
                params.leftMargin = x;
                params.topMargin = y;
                hand.setLayoutParams(params);
            }
        });
    }

    /**
     * 加载大图，根据当前选中的点信息获取大图路径并解码显示。
     */
    private void loadBigImage() {
        Map<String, Object> currentPoint = points.get(currentIndex);
        String bgUrl = ConfigDataUtil.findMainUrl(configMap);
        String clickUrl = (String) currentPoint.get("clickUrl");
        File imageFile = new File(getExternalFilesDir(null), bgUrl + clickUrl);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        options.inSampleSize = calculateInSampleSize(imageFile);
        Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
        bigimgs.setImageBitmap(bitmap);
    }

    /**
     * 处理遥控器方向键按下事件的公共逻辑：更新手型图标位置，大图可见时重新加载。
     *
     * @param direction 方向常量，如 KEY_UP、KEY_DOWN、KEY_LEFT、KEY_RIGHT
     */
    private void handleDirectionPressed(int direction) {
        if (!points.isEmpty()) {
            Map<String, Object> newPoint = setCurrentPoint(currentIndex, direction);
            updateHands(newPoint);
        }
        if (bigimgs.getVisibility() == View.VISIBLE) {
            loadBigImage();
        }
    }

    @Override
    public void onUpPressed() { handleDirectionPressed(KEY_UP); }

    @Override
    public void onDownPressed() { handleDirectionPressed(KEY_DOWN); }

    @Override
    public void onLeftPressed() { handleDirectionPressed(KEY_LEFT); }

    @Override
    public void onRightPressed() { handleDirectionPressed(KEY_RIGHT); }

    /**
     * 处理返回键按下事件，如果大图可见则重新加载图片并隐藏大图，否则执行默认返回操作。
     */
    @Override
    public void onBackPressed() {
        if (bigimgs.getVisibility() == View.VISIBLE) {
            loadImagesAsync();
            bigimgs.setVisibility(View.GONE);
        } else {
            super.onBackPressed();
        }
    }

    /**
     * 处理回车键按下事件，如果大图不可见则加载大图并显示。
     */
    @Override
    public void onEnterPressed() {
        if (bigimgs.getVisibility() == View.GONE) {
            loadBigImage();
            bigimgs.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 处理菜单键按下事件，启动设置页面并捕获可能的异常。
     */
    @Override
    public void onMenuPressed() {
        if (!isFinishing() && !isDestroyed()) {
            try {
                startActivityForResult(new Intent(this, MySettings.class), REQUEST_CODE_SETTINGS);
            } catch (Exception e) {
                LogUtils.e("启动设置页面失败: " + e.getMessage());
            }
        }
    }

    /**
     * 处理 Activity 返回结果事件，根据请求码和结果码进行相应处理。
     *
     * @param requestCode 请求码
     * @param resultCode  结果码
     * @param data        返回的数据
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        LogUtils.e("返回监听:requestCode" + requestCode + ",resultCode" + resultCode);
        if (requestCode == REQUEST_CODE_SETTINGS && resultCode == 0) {
            loadImagesAsync();
        }
    }

    /**
     * 处理重置键按下事件，弹出确认对话框，根据用户选择重置配置并重启应用。
     */
    @Override
    public void onResetPressed() {
        LogUtils.e("onResetPressed");
        new AlertDialog.Builder(this)
                .setTitle("重置配置")
                .setMessage("是否重置配置？")
                .setPositiveButton("确定", (dialog, which) -> {
                    ConfigLoader.resetConfig(this);
                    restartApp();
                })
                .setNegativeButton("取消", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }

    /**
     * 重启应用，通过 AlarmManager 设置一个定时任务，在短时间后重新启动应用。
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

    /**
     * 处理数字键按下事件，根据数字查找对应页面信息并加载图片。
     *
     * @param number 按下的数字键对应的数字
     */
    @Override
    public void onNumberPressed(int number) {
        LogUtils.e("NumberPressed", "Number: " + number);
        Map<String, Object> finPage = ConfigDataUtil.findBtnId(configMap, number);
        String baseUrl = (String) configMap.get("baseUrl");
        String juliUrl = ConfigDataUtil.getMainResolutionJuliUrl(configMap);
        String bgUrl = baseUrl + finPage.get("subUrl") + juliUrl;

        List<Map<String, Object>> tempPoints = ConfigDataUtil.getMainPoints(configMap, getCurrentOrientationValue() );
        points.clear();
        if (tempPoints != null) {
            myrelaLayout.removeAllViews();
            points.addAll(tempPoints);
        }
        try {
            maxIndex = points.size() - 1;
        } catch (Exception e) {
            LogUtils.e("MainActivity", "无效的图片配置" + e.getMessage());
            return;
        }

        if (bgUrl == null || points.isEmpty()) {
            LogUtils.e("MainActivity", "无效的图片配置");
            return;
        }

        for (int i = 0; i < points.size(); i++) {
            Map<String, Object> pointMap = points.get(i);
            String imgPath = (String) pointMap.get("img");
            String imagePath = bgUrl + imgPath;
            File imageFile = new File(getExternalFilesDir(null), imagePath);

            if (isValidImagePath(imagePath, imageFile)) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inPreferredConfig = Bitmap.Config.RGB_565;
                options.inSampleSize = calculateInSampleSize(imageFile);
                Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
                if (bitmap != null) {
                    addImageToLayout(bitmap);
                }
            }
        }
    }

    /**
     * 处理自定义按键按下事件，记录按键码日志并返回 false。
     *
     * @param keyCode 自定义按键的按键码
     * @return 事件是否被处理，这里返回 false 表示未处理
     */
    @Override
    public boolean onCustomKeyPressed(int keyCode) {
        LogUtils.e("CustomKeyPressed", "KeyCode: " + keyCode);
        return false;
    }

    /**
     * 处理权限请求结果事件，根据请求码记录日志。
     *
     * @param requestCode  请求码
     * @param permissions  请求的权限列表
     * @param grantResults 权限授予结果列表
     * @param deviceId     设备 ID
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId);

        LogUtils.e("onRequestPermissionsResult: " + grantResults[1]);

    }

    /**
     * 处理屏幕配置变化事件，根据新的屏幕方向执行相应逻辑。
     *
     * @param newConfig 新的配置信息
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        String orientation = (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) ? "竖屏" : "横屏";
        LogUtils.d("MainActivity", "屏幕方向变化：当前为" + orientation);
        loadImagesAsync();
    }

    // 或直接返回原始值（根据需求选择）
    private int getCurrentOrientationValue() {
        return getResources().getConfiguration().orientation;
    }
}