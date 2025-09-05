package com.truicompany.trui.Service;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.view.accessibility.AccessibilityEvent;

import com.truicompany.trui.utils.LogUtils;

public class MyAccessibilityService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        try {
            // 处理事件的逻辑
            // 确保这里没有异常抛出
        } catch (Exception e) {
            // 记录异常信息
            LogUtils.e("MyAccessibilityService", "处理事件时出错: " + e.getMessage());
        }
    }

    @Override
    public void onInterrupt() {
        // 服务中断时的处理
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPE_VIEW_HOVER_ENTER;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        setServiceInfo(info);
    }
}