package com.truicompany.trui.controlls;

import android.content.Context;
import android.view.KeyEvent;

import com.truicompany.trui.utils.LogUtils;

public class RemoteControlManager {
    private final Context context;
    private final RemoteControlListener listener;

    // 标准按键常量
    public static final int KEY_UP = 19;    // 上
    public static final int KEY_DOWN = 20;  // 下
    public static final int KEY_LEFT = 21;  // 左
    public static final int KEY_RIGHT = 22; // 右
    public static final int KEY_ENTER = 66; // 确定
    public static final int KEY_BACK = 4;   // 返回
    public static final int KEY_MENU = 9;   // 菜单
    public static final int KEY_RESET = 111; // 重置

    // 功能键区
    public static final int KEY_CUSTOM_10 = 10;
    public static final int KEY_CUSTOM_11 = 11;
    public static final int KEY_CUSTOM_61 = 61;
    public static final int KEY_CUSTOM_13 = 13;
    public static final int KEY_CUSTOM_14 = 14;
    public static final int KEY_CUSTOM_15 = 15;
    public static final int KEY_CUSTOM_45 = 45;
    public static final int KEY_CUSTOM_51 = 51;
    public static final int KEY_CUSTOM_33 = 33;
    public static final int KEY_CUSTOM_43 = 43;
    public static final int KEY_CUSTOM_44 = 44;
    public static final int KEY_CUSTOM_113 = 113;

    //public static final int KEY_CUSTOM_133 = 113;  13重复回车了
    public static final int KEY_CUSTOM_72 = 72;
    public static final int KEY_CUSTOM_29 = 29;
    public static final int KEY_CUSTOM_47 = 47;
    public static final int KEY_CUSTOM_32 = 32;
    public static final int KEY_CUSTOM_34 = 34;
    public static final int KEY_CUSTOM_35 = 35;
    public static final int KEY_CUSTOM_36 = 36;

    public static final int KEY_CUSTOM_74 = 74;
    public static final int KEY_CUSTOM_40 = 40;
    public static final int KEY_CUSTOM_39 = 39;
    public static final int KEY_CUSTOM_75 = 75;
    public static final int KEY_CUSTOM_68 = 68;
    public static final int KEY_CUSTOM_16 = 16;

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
                case KEY_MENU:
                    listener.onMenuPressed();
                    return true;
                case KEY_RESET:
                    listener.onResetPressed();
                    LogUtils.d("重置");
                    return true;
                // 处理功能键区
                case KEY_CUSTOM_10:
                case KEY_CUSTOM_11:
                //case KEY_CUSTOM_61:
                case KEY_CUSTOM_13:
                case KEY_CUSTOM_14:
                case KEY_CUSTOM_15:
                case KEY_CUSTOM_45:
                case KEY_CUSTOM_51:
                case KEY_CUSTOM_33:
                case KEY_CUSTOM_43:
                case KEY_CUSTOM_44:
                case KEY_CUSTOM_113:
                case KEY_CUSTOM_72:
                case KEY_CUSTOM_29:
                case KEY_CUSTOM_47:
                case KEY_CUSTOM_32:
                case KEY_CUSTOM_34:
                case KEY_CUSTOM_35:
                case KEY_CUSTOM_36:
                case KEY_CUSTOM_74:
                case KEY_CUSTOM_40:
                case KEY_CUSTOM_39:
                case KEY_CUSTOM_75:
                case KEY_CUSTOM_68:
                case KEY_CUSTOM_16:

                    ((ExtendedRemoteControlListener) listener).onNumberPressed(keyCode);

                    return true;
                default:
                    // 处理其他自定义按键
                    if (listener instanceof ExtendedRemoteControlListener) {
                        return ((ExtendedRemoteControlListener) listener).onCustomKeyPressed(keyCode);
                    }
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
        void onNumberPressed(int number);
        boolean onCustomKeyPressed(int keyCode);
    }
}
