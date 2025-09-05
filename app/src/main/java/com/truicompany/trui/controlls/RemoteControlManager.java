package com.truicompany.trui.controlls;

import android.content.Context;
import android.view.KeyEvent;

import com.truicompany.trui.utils.LogUtils;
import org.json.JSONException;

public class RemoteControlManager {
    private final Context context;
    private final RemoteControlListener listener;

    // 标准按键常量
    public static final int KEY_UP = 19;    // 上
    public static final int KEY_DOWN = 20;  // 下
    public static final int KEY_LEFT = 21;  // 左
    public static final int KEY_RIGHT = 22; // 右
    public static final int KEY_ENTER = 23; // 确定
    public static final int KEY_BACK = 4;   // 返回

    /***
     * 目录（菜单）
     */
    public static final int KEYCODE_SFUN_1 = 321;
    /***
     * 字母
     */
    public static final int KEYCODE_SFUN_2 = 322;
    /***
     * 数字
     */
    public static final int KEYCODE_SFUN_3 = 323;
    /***
     *设置
     */
    public static final int KEYCODE_SFUN_4 = 324;
    /***
     * C
     */
    public static final int KEYCODE_SFUN_5 = 325;
    /***
     * E
     */
    public static final int KEYCODE_SFUN_6 = 326;
    /***
     * 卡通/儿童
     */
    public static final int KEYCODE_SFUN_7 = 327;
    /***
     * 散光
     */
    public static final int KEYCODE_SFUN_8 = 328;
    /***
     * 蜂窝
     */
    public static final int KEYCODE_SFUN_9 = 329;
    /***
     * 红绿
     */
    public static final int KEYCODE_SFUN_10 = 330;
    /***
     * 四点
     */
    public static final int KEYCODE_SFUN_11 = 331;
    /***
     * 十字环形
     */
    public static final int KEYCODE_SFUN_12 = 332;
    /***
     * 马氏杆
     */
    public static final int KEYCODE_SFUN_13 = 333;
    /***
     * 横屏- 横三排/竖屏- 竖一排   合并 图片不对需要重新整合(图片不对）
     */
    public static final int KEYCODE_SFUN_14 = 334;
    /***
     * 单图
     */
    public static final int KEYCODE_SFUN_15 = 335;
    /***
     * ---- 合并
     */
    public static final int KEYCODE_SFUN_16 = 336;
    /***
     * 双十
     */
    public static final int KEYCODE_SFUN_17 = 337;
    /***
     * 十字
     */
    public static final int KEYCODE_SFUN_18 = 338;
    /***
     * 门
     */
    public static final int KEYCODE_SFUN_19 = 339;
    /***
     * 平行
     */
    public static final int KEYCODE_SFUN_20 = 340;
    /***
     * 设置背景红绿色
     */
    public static final int KEYCODE_SFUN_21 = 341;
    /***
     * 新天乐
     */
    public static final int KEYCODE_SFUN_22 = 342;
    /***
     * 对比度 --- 暂无
     */
    public static final int KEYCODE_SFUN_23 = 343;
    /***
     * 色盲
     */
    public static final int KEYCODE_SFUN_24 = 344;
    /***
     * 屏保 ---- 暂无
     */
    public static final int KEYCODE_SFUN_25 = 345;
    /***
     * 3D
     */
    public static final int KEYCODE_SFUN_26 = 346;
    /***
     *  ----
     */
    public static final int KEYCODE_SFUN_27 = 347;



    // ... 其他自定义按键常量

    public RemoteControlManager(Context context, RemoteControlListener listener) {
        this.context = context;
        this.listener = listener;
    }

    /**
     * 处理遥控器按键事件
     * @param keyCode 按键代码
     * @param event 按键事件
     * @return 是否处理了该事件
     */
    public boolean handleKeyEvent(int keyCode, KeyEvent event) {
        LogUtils.d("按键事件：" + keyCode);
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            switch (keyCode) {
                case KEY_UP:
                    listener.onUpPressed();
                    return true;
                case KEY_DOWN:
                    listener.onDownPressed();
                    return true;
                case KEY_LEFT:
                    listener.onLeftPressed();
                    return true;
                case KEY_RIGHT:
                    listener.onRightPressed();
                    return true;
                case KEY_ENTER:
                    listener.onEnterPressed();
                    return true;
                case KEY_BACK:
                    listener.onBackPressed();
                    return true;
                case 0:
                    listener.onResetPressed();
                    LogUtils.d("重置");
                    return true;
                default:
                    try {
                        if (listener instanceof ExtendedRemoteControlListener) {
                            ((ExtendedRemoteControlListener) listener).onNumberPressed(keyCode);
                            return true;
                        }
                    }catch (Exception e){}
                    // 处理其他自定义按键

                    return false;
            }
        }
        return false;
    }



    /**
     * 基本遥控器事件监听接口
     */
    public interface RemoteControlListener {
        void onUpPressed();
        void onDownPressed();
        void onLeftPressed();
        void onRightPressed();
        void onEnterPressed();
        void onBackPressed();
        void onMenuPressed();
        void onResetPressed();


    }

    /**
     * 扩展遥控器事件监听接口（处理更多按键）
     */
    public interface ExtendedRemoteControlListener extends RemoteControlListener {
        void onNumberPressed(int number) throws JSONException;
        boolean onCustomKeyPressed(int keyCode);
    }
}
