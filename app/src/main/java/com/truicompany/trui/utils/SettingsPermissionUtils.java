package com.truicompany.trui.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

import static android.content.pm.PackageManager.PERMISSION_GRANTED;

public class SettingsPermissionUtils {
    private static final int REQUEST_CODE_ALL_PERMISSIONS = 1000;
    private static final int REQUEST_CODE_WRITE_SETTINGS = 1001;
    private static final int REQUEST_CODE_SYSTEM_ALERT_WINDOW = 1002;

    /**
     * 检查并请求所有危险权限和特殊权限
     * @param activity 当前 Activity
     */
    public static void checkAndRequestAllPermissions(Activity activity) {
        List<String> permissionsToRequest = new ArrayList<>();

        // 危险权限列表
        String[] dangerousPermissions = {
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.WRITE_CONTACTS,
                Manifest.permission.READ_CALENDAR,
                Manifest.permission.WRITE_CALENDAR,
                Manifest.permission.SEND_SMS,
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.READ_SMS
        };

        // 检查危险权限
        for (String permission : dangerousPermissions) {
            if (ContextCompat.checkSelfPermission(activity, permission) != PERMISSION_GRANTED) {
                permissionsToRequest.add(permission);
            }
        }

        // 请求危险权限
        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(activity,
                    permissionsToRequest.toArray(new String[0]),
                    REQUEST_CODE_ALL_PERMISSIONS);
        }

        // 检查并请求特殊权限
        checkAndRequestSpecialPermissions(activity);
    }

    /**
     * 检查并请求特殊权限
     * @param activity 当前 Activity
     */
    private static void checkAndRequestSpecialPermissions(Activity activity) {
        // 检查 WRITE_SETTINGS 权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(activity)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivityForResult(intent, REQUEST_CODE_WRITE_SETTINGS);
        }

        // 检查 SYSTEM_ALERT_WINDOW 权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(activity)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivityForResult(intent, REQUEST_CODE_SYSTEM_ALERT_WINDOW);
        }
    }

    /**
     * 处理权限请求结果
     * @param activity 当前 Activity
     * @param requestCode 请求码
     * @param permissions 请求的权限数组
     * @param grantResults 权限授予结果数组
     */
    public static void handlePermissionResult(Activity activity, int requestCode,
                                              @NonNull String[] permissions,
                                              @NonNull int[] grantResults) {
        switch (requestCode) {
            case REQUEST_CODE_ALL_PERMISSIONS:
                // 处理危险权限请求结果
                boolean allGranted = true;
                for (int result : grantResults) {
                    if (result != PERMISSION_GRANTED) {
                        allGranted = false;
                        break;
                    }
                }
                if (allGranted) {
                    // 所有危险权限已授予
                } else {
                    // 部分危险权限未授予
                }
                break;
            case REQUEST_CODE_WRITE_SETTINGS:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.System.canWrite(activity)) {
                    // WRITE_SETTINGS 权限已授予
                } else {
                    // WRITE_SETTINGS 权限未授予
                }
                break;
            case REQUEST_CODE_SYSTEM_ALERT_WINDOW:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(activity)) {
                    // SYSTEM_ALERT_WINDOW 权限已授予
                } else {
                    // SYSTEM_ALERT_WINDOW 权限未授予
                }
                break;
        }
    }
}