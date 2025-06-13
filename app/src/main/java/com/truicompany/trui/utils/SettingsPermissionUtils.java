package com.truicompany.trui.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

import static android.content.pm.PackageManager.PERMISSION_GRANTED;

public class SettingsPermissionUtils {

    public static final int REQUEST_CODE_WRITE_SETTINGS = 1001;
    public static final int REQUEST_CODE_STORAGE = 1002;

    /**
     * 检查并请求修改系统设置权限（如亮度、色彩对比）
     * @param activity 当前 Activity
     */
    public static void checkAndRequestWriteSettingsPermission(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(activity)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivityForResult(intent, REQUEST_CODE_WRITE_SETTINGS);
        }
    }

    /**
     * 检查是否有修改系统设置权限（如亮度、色彩对比）
     * @param activity 当前 Activity
     * @return 是否有该权限
     */
    public static boolean hasWriteSettingsPermission(Activity activity) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.System.canWrite(activity);
    }

    /**
     * 检查并请求存储权限
     * @param activity 当前 Activity
     */
    @RequiresApi(api = Build.VERSION_CODES.R)
    public static void checkAndRequestStoragePermission(Activity activity) {
        List<String> permissionsToRequest = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE) != PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.MANAGE_EXTERNAL_STORAGE) != PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.MANAGE_EXTERNAL_STORAGE);
        }
        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(activity,
                    permissionsToRequest.toArray(new String[0]),
                    REQUEST_CODE_STORAGE);
        }
    }

    /**
     * 检查是否有存储权限
     * @param activity 当前 Activity
     * @return 是否有该权限
     */
    public static boolean hasStoragePermission(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }
        return ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE) == PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PERMISSION_GRANTED;
    }
}