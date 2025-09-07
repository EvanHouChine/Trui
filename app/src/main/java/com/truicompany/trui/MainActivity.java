package com.truicompany.trui;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.truicompany.trui.controlls.RemoteControlManager;
import com.truicompany.trui.tools.ConfigLoader;
import com.truicompany.trui.utils.*;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.truicompany.trui.controlls.RemoteControlManager.*;

/**
 * MainActivity 是应用的主活动类，负责初始化界面、加载配置、处理图片加载以及遥控器事件。
 * 实现了 RemoteControlManager.RemoteControlListener 和 RemoteControlManager.ExtendedRemoteControlListener 接口，
 * 用于处理遥控器的按键事件。
 */
public class MainActivity extends AppCompatActivity implements RemoteControlListener, ExtendedRemoteControlListener {
    private static final long TOAST_INTERVAL = 2000;
    private static final int REQUEST_CODE_SETTINGS = 1001;
    private static long lastToastTime = 0;

    private RemoteControlManager remoteControlManager;
    private ImageView hand;
    private ImageView bigimgs;
    private JSONArray points = new JSONArray();
    private int currentIndex = 0;
    private int maxIndex;
    private int minIndex = 0;
    private LinearLayout lin_hp;
    private String TextOritations = "landscape/";
    private boolean isEDbd = false;

    private List<String> out_list = new ArrayList<>();
    private List<String> in_list = new ArrayList<>();

    private int UP_Down_Size = 0;
    private int Left_Right_Size = 0;

    private String Dbd_SOn = "";

    private int index_Out = 0;
    private int index_In = 0;

    private String nowComon = "";

    private String nowComonE = "";
    private String Out_nowComon = "";

    private String Edbd_Click = "0.1";




    // 新增：缓存 SurfaceFlinger 服务实例（主线程获取）


    /**
     * Activity 创建时调用的方法，负责初始化界面、加载配置、请求权限等操作。
     *
     * @param savedInstanceState 保存的实例状态，如果 Activity 被重新创建，该参数会包含之前保存的状态信息。
     */
    @SuppressLint("WrongConstant")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main2);
        initializeSharedPreferences();
        requestPermissionsIfNeeded();
        initializeViews();
        loadConfiguration();
        loadImagesWithErrorHandling();
        initializeHandPosition();
        initializeRemoteControl();
    }


    /**
     * 请求必要的权限，包括存储权限和设置权限。
     */
    private void requestPermissions() {
        SettingsPermissionUtils.checkAndRequestAllPermissions(this);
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
     * 根据背景 URL 和点信息列表加载图片

     * @param points 点信息列表
     */



    /**
     * 将 Bitmap 图片添加到布局中，通过加载布局文件并设置 ImageView 的图片。
     *
     * @param bitmap   要显示的 Bitmap 图片
     */
    private void addImageToLayout(Bitmap bitmap) {
        if(bitmap == null)return;

        ImageView imageView = findViewById(R.id.loadimgs);
        imageView.setImageBitmap(bitmap);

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
     * 分发按键事件，将事件传递给 RemoteControlManager 处理。
     *
     * @param event 按键事件对象
     * @return 如果事件被处理返回 true，否则返回 false
     */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {

        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {

            if (bigimgs.getVisibility() == View.VISIBLE ) {
                loadImagesAsync();
                bigimgs.setVisibility(View.GONE);
//            lin_hp.setVisibility(View.GONE);
            }
            return true;
        }
        return remoteControlManager.handleKeyEvent(event.getKeyCode(), event);
    }

    /**
     * 根据当前索引和方向计算新的点信息，处理遥控器按键事件对应的位置变化。
     *
     * @param currentIndex 当前的索引
     * @param direction    方向，如 KEY_UP、KEY_DOWN 等
     * @return 新的点信息，如果无效则返回 null
     */
    private JSONObject setCurrentPoint(int currentIndex, int direction) {
        if (points.isEmpty()) {
            return null;
        }

        try {
            // 获取每行的点数
            List<Integer> rowNumList = getRowNumList();
            if (rowNumList.isEmpty()) {
                return null;
            }

            // 计算当前所在行和列
            int currentRow = 0;
            int currentCol = currentIndex;
            int accumulatedPoints = 0;

            for (int i = 0; i < rowNumList.size(); i++) {
                int rowSize = rowNumList.get(i);
                if (currentIndex < accumulatedPoints + rowSize) {
                    currentRow = i;
                    currentCol = currentIndex - accumulatedPoints;
                    break;
                }
                accumulatedPoints += rowSize;
            }

            // 根据方向更新行和列
            switch (direction) {
                case KEY_UP:
                    currentRow = Math.max(0, currentRow - 1);
                    currentCol = Math.min(currentCol, rowNumList.get(currentRow) - 1);
                    break;
                case KEY_DOWN:
                    currentRow = Math.min(rowNumList.size() - 1, currentRow + 1);
                    currentCol = Math.min(currentCol, rowNumList.get(currentRow) - 1);
                    break;
                case KEY_LEFT:
                    if (currentCol > 0) {
                        currentCol--;
                    } else {
                        currentRow = Math.max(0, currentRow - 1);
                        currentCol = rowNumList.get(currentRow) - 1;
                    }
                    break;
                case KEY_RIGHT:
                    if (currentCol < rowNumList.get(currentRow) - 1) {
                        currentCol++;
                    } else {
                        currentRow = Math.min(rowNumList.size() - 1, currentRow + 1);
                        currentCol = 0;
                    }
                    break;
                default:
                    return points.getJSONObject(currentIndex);
            }

            // 计算新的索引
            int newIndex = 0;
            for (int i = 0; i < currentRow; i++) {
                newIndex += rowNumList.get(i);
            }
            newIndex += currentCol;

            // 检查新索引是否有效
            if (newIndex < 0 || newIndex >= points.size()) {
                return null;
            }

            this.currentIndex = newIndex;
            return points.getJSONObject(newIndex);

        } catch (JSONException e) {
            LogUtils.e("MainActivity", "解析 JSON 时出错: " + e.getMessage());
            return null;
        }
    }

    /**
     * 从 Config21_5JsonParser 中获取每行的点数列表
     * @return 每行的点数列表
     * @throws JSONException 解析 JSON 时发生错误
     */
    private List<Integer> getRowNumList() throws JSONException {
        return Config21_5JsonParser.getInstance().getRowNumList(TextOritations);
    }

    /**
     * 更新手型图标的位置，根据传入的点信息设置手型图标的边距。
     *
     * @param point 包含位置信息的点对象
     */
    private void updateHands(JSONObject point) {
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

        if(isEDbd){
            //保存当前指向坐标
            Edbd_Click = point.getString("clickUrl").split("/")[1];
            Log.e("clickUrl", Edbd_Click);
        }
    }


    /**
     * 加载大图，根据当前选中的点信息获取大图路径并解码显示。
     */
    private void loadBigImage() {

        JSONObject currentPoint = points.getJSONObject(currentIndex);
        // 使用 Config21_5JsonParser 获取背景图片路径
        String clickUrl = (String) currentPoint.get("clickUrl");
        if(clickUrl.length()<6){
            Intent intent = new Intent(this, page3.class);
            intent.putExtra("common",clickUrl);
            startActivity(intent);
        }else {

            String   bgUrl = Config21_5JsonParser.getInstance().getBigUrl();
            Bitmap bitmap = BitmapFactory.decodeFile(getExternalFilesDir(null) + bgUrl + clickUrl);

            LogUtils.e("loadBigImage: " + bgUrl + clickUrl);


            if(bitmap == null)return;
            if(TextOritations.equals("portrait/")){
                Bitmap rotatedBitmap = ImageProcessor.processImage(this,90, getExternalFilesDir(null) + bgUrl + clickUrl);
                bigimgs.setImageBitmap(rotatedBitmap);
            }else{
                bigimgs.setImageBitmap(bitmap);
            }


            bigimgs.setVisibility(View.VISIBLE);

        }


//        lin_hp.setVisibility(View.VISIBLE);
    }

    /**
     * 处理遥控器上键按下事件，更新手型图标位置并在必要时加载大图。
     */
    @Override
    public void onUpPressed() {
        if(isEDbd && bigimgs.getVisibility() == View.VISIBLE) {
            getE_Dbd_UpDown(true);
            return;
        }


        if (!points.isEmpty()) {
            JSONObject newPoint = setCurrentPoint(currentIndex, KEY_UP);
            updateHands(newPoint);
        }
        if (bigimgs.getVisibility() == View.VISIBLE) {
            loadBigImage();
        }
    }

    /**
     * 处理遥控器下键按下事件，更新手型图标位置并在必要时加载大图。
     */
    @Override
    public void onDownPressed() {
        if(isEDbd && bigimgs.getVisibility() == View.VISIBLE) {
            getE_Dbd_UpDown(false);
            return;
        }


        if (!points.isEmpty()) {
            JSONObject newPoint = setCurrentPoint(currentIndex, KEY_DOWN);
            updateHands(newPoint);
        }
        if (bigimgs.getVisibility() == View.VISIBLE) {
            loadBigImage();
        }
    }

    private void showRed(){
        if(lin_hp.getVisibility() == View.GONE){
            lin_hp.setVisibility(View.VISIBLE);
        }else{
            lin_hp.setVisibility(View.GONE);
        }
    }

    /**
     * 处理遥控器左键按下事件，更新手型图标位置并在必要时加载大图。
     */
    @Override
    public void onLeftPressed() {
            if(isEDbd && bigimgs.getVisibility() == View.VISIBLE) {
            getE_Dbd_Son_Left(true);
            return;
        }


        if (!points.isEmpty()) {
            JSONObject newPoint = setCurrentPoint(currentIndex, KEY_LEFT);
            updateHands(newPoint);
        }
        if (bigimgs.getVisibility() == View.VISIBLE) {
            loadBigImage();
        }
    }

    /**
     * 处理遥控器右键按下事件，更新手型图标位置并在必要时加载大图。
     */
    @Override
    public void onRightPressed() {
            if(isEDbd && bigimgs.getVisibility() == View.VISIBLE) {
            getE_Dbd_Son_Left(false);
            return;
        }

        if (!points.isEmpty()) {
            JSONObject newPoint = setCurrentPoint(currentIndex, KEY_RIGHT);
            updateHands(newPoint);
        }
        if (bigimgs.getVisibility() == View.VISIBLE) {
            loadBigImage();
        }
    }

    /**
     * 处理返回键按下事件，如果大图可见则重新加载图片并隐藏大图，否则执行默认返回操作。
     */
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    /**
     * 处理回车键按下事件，如果大图不可见则加载大图并显示。
     */
    @Override
    public void onEnterPressed() {

        if(isEDbd){

            zhixiang_inedx(Edbd_Click);

            if (bigimgs.getVisibility() == View.GONE) {
                bigimgs.setVisibility(View.VISIBLE);
            }

            return;
        }


        if (bigimgs.getVisibility() == View.GONE) {
            loadBigImage();

        }
    }

    /**
     * 处理菜单键按下事件，启动设置页面并捕获可能的异常。
     */
    @Override
    public void onMenuPressed() {
//        if (!isFinishing() && !isDestroyed()) {
//            try {
//                startActivityForResult(new Intent(this, MySettings.class), REQUEST_CODE_SETTINGS);
//            } catch (Exception e) {
//                LogUtils.e("启动设置页面失败: " + e.getMessage());
//            }
//        }
    }

    @Override
    public void onResetPressed() {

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
            Log.e("tag","onActivityResult");

                /*
                "E"},
"儿童"},
"C"},
"英文"},
 "数字"},
 "----"},
                 */
                Log.e("tag","onActivityResult"+Config21_5JsonParser.getInstance().getMain());
                isEDbd = true;
                switch (Config21_5JsonParser.getInstance().getMain()){
                    case "E/":
                    case "E":
                        currentIndex = 0;
                        getE_Dbd();
                        loadConfiguration();
                        loadImagesAsync();
                        break;
                    case "儿童/":
                    case "C/":
                    case "英文/":
                    case "数字/":
                    case "儿童":
                    case "C":
                    case "英文":
                    case "数字":
                        currentIndex = 0;
                        loadConfiguration();
                        loadImagesAsync();
                        break;
                    case "----":
                        Log.e("tag","22");
                        break;
                    default:
                        Log.e("tag","33");
                        startActivity(new Intent(this, page3.class));
                        break;
                }

        }
    }



    /**
     * 处理数字键按下事件，根据数字查找对应页面信息并加载图片。
     *
     * @param number 按下的数字键对应的数字
     */
    @Override
    public void onNumberPressed(int number){

        for (RemoteMenu remoteMenu : RemoteMenu.values()) {
            if (number == remoteMenu.getVelue()) {
                Log.e("TAG", "onNumberPressed: " + remoteMenu + ":" + remoteMenu.getVelue());
            }
        }

        isEDbd =false;
        switch (number){

            case KEYCODE_SFUN_21 : showRed();break;
            case KEYCODE_SFUN_15 : startMeun(1);break;
//            case KEYCODE_SFUN_14 : startMeun(0);break;
            case KEYCODE_SFUN_16: startPage2(); break;//没设置 暂时不知道是什么
            case KEYCODE_SFUN_27 : startMeun(2); break;

            case KEYCODE_SFUN_6 :
                Config21_5JsonParser.getInstance().setMain(ConfigstanParse.getInstance().getKeyMeunsStr(number));
                currentIndex = 0;
                loadConfiguration();
                getE_Dbd();
                loadImagesAsync();
                break;

            case KEYCODE_SFUN_2 :
            case KEYCODE_SFUN_3 :
            case KEYCODE_SFUN_5 :

            case KEYCODE_SFUN_7 :
                Config21_5JsonParser.getInstance().setMain(ConfigstanParse.getInstance().getKeyMeunsStr(number));
                loadConfiguration();
                loadImagesAsync();
                break;
            case KEYCODE_SFUN_1:
                startMeun(0);
                break;
            case KEYCODE_SFUN_4:
                startActivityForResult(new Intent(this, MySettings.class), REQUEST_CODE_SETTINGS);
                break;

            case KEYCODE_SFUN_8:
            case KEYCODE_SFUN_9 :
            case KEYCODE_SFUN_10:
            case KEYCODE_SFUN_11:
            case KEYCODE_SFUN_12:
            case KEYCODE_SFUN_13:
            case KEYCODE_SFUN_14:
            case KEYCODE_SFUN_17:
            case KEYCODE_SFUN_18:
            case KEYCODE_SFUN_19:
            case KEYCODE_SFUN_20:
            case KEYCODE_SFUN_22:
            case KEYCODE_SFUN_23:
            case KEYCODE_SFUN_24:
            case KEYCODE_SFUN_25:
            case KEYCODE_SFUN_26: {
                Log.e("tag","28功能区");
                String keyMeuns = ConfigstanParse.getInstance().getKeyMeuns(number);
                if(keyMeuns.length() > 6){
                    //功能区
                    startPage3(keyMeuns);
                }else {

                }
                break;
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




    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // 检查是否是屏幕方向变化
        if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            LogUtils.d("MainActivity", "屏幕方向变化：当前为竖屏");
            Config21_5JsonParser.getInstance().setOritaions("portrait/");
            // 竖屏时的逻辑（如重新加载竖屏布局的图片）

            loadImagesAsync(); // 示例：重新加载图片
        } else if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            LogUtils.d("MainActivity", "屏幕方向变化：当前为横屏");
            Config21_5JsonParser.getInstance().setOritaions("landscape/");
            // 横屏时的逻辑（如调整布局参数）

            loadImagesAsync(); // 示例：重新加载图片
        }
    }

    // 或直接返回原始值（根据需求选择）
    private int getCurrentOrientationValue() {
        return getResources().getConfiguration().orientation;
    }

    /**
     * 异步加载图片，根据配置信息获取图片路径，检查图片有效性，并在 UI 线程中加载图片。
     */
    private void loadImagesAsync() {

        updateMaxIndex();


        Bitmap bitmap = BitmapFactory.decodeFile(getExternalFilesDir(null) +nowComon);
        if(bitmap ==null)return;
        if(TextOritations.equals("portrait/")){
            // 旋转Bitmap -90度
            Bitmap processedBitmap = ImageProcessor.processImage(this,90, getExternalFilesDir(null) +nowComon);
            if (processedBitmap != null) {
                addImageToLayout(processedBitmap);
            }
        }else {
            addImageToLayout(bitmap);
        }


    }


    private void initializeSharedPreferences() {
        SharedPreferencesUtil.init(this);
    }

    private void requestPermissionsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            requestPermissions();
        }
    }

    private void initializeViews() {

        bigimgs = findViewById(R.id.bigimgs);
        hand = findViewById(R.id.myhands);
        lin_hp = findViewById(R.id.lin_hp);
        TextOritations = getCurrentOrientationValue() == 1 ? "portrait/" :  "landscape/";
        lin_hp.setVisibility(View.GONE);
        Config21_5JsonParser.getInstance().setOritaions(TextOritations);

    }


    private void loadConfiguration() {
        LogUtils.d("MainActivity", "屏幕方向: " + getCurrentOrientationValue());
        try {
            Config21_5JsonParser.getInstance().init(this);
            ConfigstanParse.getInstance().init(this);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        SharedPreferencesUtil.putData("config", Config21_5JsonParser.getInstance().getConfigJson());

        if(Config21_5JsonParser.getInstance().getMain().equals("E/")){
            getE_Dbd();
        }

        nowComon = Config21_5JsonParser.getInstance().getCommonUrl();
        points =  Config21_5JsonParser.getInstance().getPointsFromResolution();
        Log.e("MainActivity", "通用图路径: " + nowComon);


    }

    /**
     * 统一处理图片加载及异常
     */
    private void loadImagesWithErrorHandling() {

        loadImagesAsync();
    }

    private void initializeHandPosition() {
        try {
            //Log.d("points", "initializeHandPosition: "+points.getJSONObject(minIndex));
            updateHands(points.getJSONObject(minIndex));
        } catch (Exception e) {
            LogUtils.e("MainActivity", "points错误,坐标不存在" + e.getMessage());
        }
    }

    private void initializeRemoteControl() {
        remoteControlManager = new RemoteControlManager(this, this);
    }


    private void updateMaxIndex() {
        try {
            maxIndex = points.size() - 1;
        } catch (RuntimeException e) {
            LogUtils.e("MainActivity", "无效的图片配置" + e.getMessage());
        }
    }




    // 新增：同步锁对象（用于保护 SurfaceFlinger 相关操作）


    /**
     * 解码图片（修改后：使用局部列表避免竞态条件）
     */



    /**
     * Activity 销毁时调用的方法，关闭图片加载线程池。
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();

    }

    private void startMeun(int i){
        Log.e("MainActivity", "startMeun: " + i);
        Intent intent = new Intent(this, MyMeuns.class);
        intent.putExtra("position", i);
        startActivityForResult(intent,REQUEST_CODE_SETTINGS);
    }

    private void startPage2(){
        Log.e("MainActivity", "page2: " );
        Intent intent = new Intent(this, page2.class);
        startActivity(intent);
    }

    private void startPage3(String path){
        Intent intent = new Intent(this, page3.class);
        intent.putExtra("common",path);
        startActivity(intent);
    }

    enum  RemoteMenu{
        KEYCODE_SFUN_1(321),
        KEYCODE_SFUN_2(322),
        KEYCODE_SFUN_3(323),
        KEYCODE_SFUN_4(324),
        KEYCODE_SFUN_5(325),
        KEYCODE_SFUN_6(326),
        KEYCODE_SFUN_7(327),
        KEYCODE_SFUN_8(328),
        KEYCODE_SFUN_9(329),
        KEYCODE_SFUN_10(330),
        KEYCODE_SFUN_11(331),
        KEYCODE_SFUN_12(332),
        KEYCODE_SFUN_13(333),
        KEYCODE_SFUN_14(334),
        KEYCODE_SFUN_15(335),
        KEYCODE_SFUN_16(336),
        KEYCODE_SFUN_17(337),
        KEYCODE_SFUN_18(338),
        KEYCODE_SFUN_19(339),
        KEYCODE_SFUN_20(340),
        KEYCODE_SFUN_21(341),
        KEYCODE_SFUN_22(342),
        KEYCODE_SFUN_23(343),
        KEYCODE_SFUN_24(344),
        KEYCODE_SFUN_25(345),
        KEYCODE_SFUN_26(346),
        KEYCODE_SFUN_27(347);

        private final int value;
        RemoteMenu(int i) {
            value = i;
        }

        public int getVelue() {
            return value;
        }
    }

    //获取e下高对比度图片
    private void getE_Dbd(){
        out_list.clear();
        isEDbd = true;
        nowComonE = Config21_5JsonParser.getInstance().getBigUrlE();
        Log.e("location",nowComonE);
        File[] filesDir = new File(getExternalFilesDir(null),nowComonE).listFiles();

        Log.e("TAG", "getE_Dbd: "+ filesDir );

        if(filesDir != null && filesDir.length > 0){
            for (File file : filesDir) {
                out_list.add(file.getAbsolutePath());
            }
            index_Out = out_list.size();
        }

        Log.e("TAG", "getE_Dbd: " + out_list.toString());


        Out_nowComon = out_list.get(0);
        getE_Dbd_UpDown(true);


    }

    // 提取文件名中括号内的数字
    private static int extractNumber(String fileName) {
        // 格式固定为 "(数字).png"，直接截取数字部分
        // 例如："(3).png" -> 从索引1到2截取"3"
        return Integer.parseInt(fileName.substring(fileName.indexOf('(')+1, fileName.indexOf(')')));
    }

    private void getE_Dbd_UpDown(boolean up){
        in_list.clear();
        index_In = 0;
        if(up){
            if(index_Out >=1){
                index_Out--;

            }
        }else {
            if(index_Out < out_list.size()-1){
                index_Out++;
            }
        }
        Out_nowComon = out_list.get(index_Out);
        File[] filesDir = new File(Out_nowComon).listFiles();
        if(filesDir != null && filesDir.length > 0){
            for (File file : filesDir) {
                in_list.add(file.getAbsolutePath());
            }
            index_In = in_list.size();
        }



        getE_Dbd_Son_Left(true);

    }

    private void getE_Dbd_Son_Left(boolean left){
        if(left){
            if(index_In >=1){
                index_In--;

            }
        }else {
            if(index_In < in_list.size()-1){
                index_In++;
            }
        }

        // 按括号内数字升序排序（核心逻辑）
        Log.e("TAG", "getE_Dbd_Son_Left: " + in_list.toString());
        //in_list.sort(Comparator.comparingInt(MainActivity::extractNumber));
        //System.out.println("升序排序后: " + in_list);
        String locatings = in_list.get(index_In);
        Log.e("tag","大图路径"+locatings);



        SetBigImgs(locatings);

    }

    private void zhixiang_inedx(String path){
        Log.e("tt","enter判断点path"+path);
        index_In = 0;
        for (int i = 0; i < out_list.size(); i++) {
            Log.e("tt","enter判断点"+out_list.get(i));
            Log.e("tt","enter判断点"+out_list.get(i).split("对比度")[1]);
            if(out_list.get(i).contains(path)){
                index_Out = i;
                Out_nowComon = out_list.get(i);
                index_Out ++;
                getE_Dbd_UpDown(true);
                break;
            }
        }
    }

    private void SetBigImgs(String imgs){
        Bitmap bitmap = BitmapFactory.decodeFile(imgs);
        if(bitmap == null)return;
        if(TextOritations.equals("portrait/")){
            Bitmap rotatedBitmap = ImageProcessor.processImage(this,90, imgs);
            bigimgs.setImageBitmap(rotatedBitmap);
        }else{
            bigimgs.setImageBitmap(bitmap);
        }
    }

}
