package com.truicompany.trui.controlls;

import android.view.KeyEvent;

import com.truicompany.trui.utils.LogUtils;

public class RemoteControlManager {
    private final RemoteControlListener listener;

    // 标准按键常量
    public static final int KEY_UP = 19;
    public static final int KEY_DOWN = 20;
    public static final int KEY_LEFT = 21;
    public static final int KEY_RIGHT = 22;
    public static final int KEY_ENTER = 66;
    public static final int KEY_BACK = 4;
    public static final int KEY_MENU = 8;
    public static final int KEY_RESET = 111;

    // 数字键范围
    private static final int KEY_NUM_START = 67;
    private static final int KEY_NUM_END = 101;

    public RemoteControlManager(RemoteControlListener listener) {
        this.listener = listener;
    }

    /**
     * 处理遥控器按键事件
     */
    public boolean handleKeyEvent(int keyCode, KeyEvent event) {
        LogUtils.d("按键事件：" + keyCode);
        if (event.getAction() != KeyEvent.ACTION_DOWN) return false;

        switch (keyCode) {
            case KEY_UP:        listener.onUpPressed();     return true;
            case KEY_DOWN:      listener.onDownPressed();   return true;
            case KEY_LEFT:      listener.onLeftPressed();   return true;
            case KEY_RIGHT:     listener.onRightPressed();  return true;
            case KEY_ENTER:     listener.onEnterPressed();  return true;
            case KEY_BACK:      listener.onBackPressed();   return true;
            case KEY_MENU:      listener.onMenuPressed();   return true;
            case KEY_RESET:     listener.onResetPressed();  return true;
            default:
                if (keyCode >= KEY_NUM_START && keyCode <= KEY_NUM_END) {
                    ((ExtendedRemoteControlListener) listener).onNumberPressed(keyCode);
                    return true;
                }
                if (listener instanceof ExtendedRemoteControlListener) {
                    return ((ExtendedRemoteControlListener) listener).onCustomKeyPressed(keyCode);
                }
                return false;
        }
    }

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

    public interface ExtendedRemoteControlListener extends RemoteControlListener {
        void onNumberPressed(int number);
        boolean onCustomKeyPressed(int keyCode);
    }
}