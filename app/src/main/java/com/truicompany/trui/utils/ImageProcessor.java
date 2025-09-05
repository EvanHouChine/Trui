package com.truicompany.trui.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;

public class ImageProcessor {
    private static final String TAG = "ImageProcessor";
    // 目标尺寸：1080x1920
    private static final int TARGET_WIDTH = 1080;
    private static final int TARGET_HEIGHT = 1920;

    /**
     * 处理图片：向左旋转并缩放到目标尺寸
     * @param context 上下文
     * @param imageUri 图片URI
     * @return 处理后的Bitmap
     */
    public static Bitmap processImage(Context context,float degrees, String imageUri) {
        try {
            // 从URI获取输入流


            // 先获取图片的原始尺寸，避免直接加载大图片导致OOM
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true; // 仅获取尺寸信息
            BitmapFactory.decodeFile(imageUri,options);


            // 原始图片宽高
            int originalWidth = options.outWidth;
            int originalHeight = options.outHeight;
            Log.d(TAG, "原始图片尺寸: " + originalWidth + "x" + originalHeight);

            // 重新打开输入流


            // 计算采样率，减少内存占用
            options.inSampleSize = calculateInSampleSize(originalWidth, originalHeight);
            options.inJustDecodeBounds = false; // 实际加载图片
            options.inPreferredConfig = Bitmap.Config.RGB_565; // 节省内存
            options.inDither = true;

            // 解码图片
            Bitmap originalBitmap =    BitmapFactory.decodeFile(imageUri,options);


            if (originalBitmap == null) {
                Log.e(TAG, "无法解码图片");
                return null;
            }

            // 向左旋转90度
            Bitmap rotatedBitmap = rotateLeft(originalBitmap,degrees);

            // 缩放图片到目标尺寸
            Bitmap scaledBitmap = scaleBitmap(rotatedBitmap, TARGET_WIDTH, TARGET_HEIGHT);

            // 释放中间对象
            if (originalBitmap != scaledBitmap) {
                originalBitmap.recycle();
            }
            if (rotatedBitmap != scaledBitmap && !rotatedBitmap.isRecycled()) {
                rotatedBitmap.recycle();
            }

            Log.d(TAG, "处理后图片尺寸: " + scaledBitmap.getWidth() + "x" + scaledBitmap.getHeight());
            return scaledBitmap;

        } catch (Exception e) {
            Log.e(TAG, "处理图片失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 计算采样率
     */
    private static int calculateInSampleSize(int width, int height) {
        int inSampleSize = 1;

        // 计算旋转后的尺寸（宽高互换）
        int rotatedWidth = height;
        int rotatedHeight = width;

        // 如果旋转后的尺寸仍然大于目标尺寸，则计算采样率
        if (rotatedWidth > TARGET_WIDTH || rotatedHeight > TARGET_HEIGHT) {
            final int halfWidth = rotatedWidth / 2;
            final int halfHeight = rotatedHeight / 2;

            // 计算最大的inSampleSize值，该值为2的幂，同时保持
            // 得到的宽高都大于或等于目标宽高
            while ((halfWidth / inSampleSize) >= TARGET_WIDTH
                    && (halfHeight / inSampleSize) >= TARGET_HEIGHT) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }

    /**
     * 将图片向左旋转90度
     */
    private static Bitmap rotateLeft(Bitmap bitmap,float degrees) {
        Matrix matrix = new Matrix();
        matrix.postRotate(-degrees); // 自定义旋转

        return Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.getWidth(),
                bitmap.getHeight(),
                matrix,
                true
        );
    }

    /**
     * 缩放Bitmap到指定尺寸
     */
    private static Bitmap scaleBitmap(Bitmap bitmap, int targetWidth, int targetHeight) {
        // 计算缩放比例
        float scaleWidth = ((float) targetWidth) / bitmap.getWidth();
        float scaleHeight = ((float) targetHeight) / bitmap.getHeight();

        // 取最小的缩放比例，保持图片比例
        float scale = Math.min(scaleWidth, scaleHeight);

        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);

        return Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.getWidth(),
                bitmap.getHeight(),
                matrix,
                true
        );
    }
}
