package com.truicompany.trui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class VisionChartView extends View {
    private Paint paint;
    private static final List<String> SYMBOLS = Arrays.asList("C", "D", "E", "F", "L", "O", "P", "T", "Z");
    private static final List<String> SNELLEN_FRACTIONS = Arrays.asList("20/200", "20/100", "20/50", "20/40", "20/30", "20/20", "20/15", "20/10");
    private static final int LINE_COUNT = SNELLEN_FRACTIONS.size();
    private static final float TEST_DISTANCE_METERS = 6f;
    private static final float SIZE_20_20_MM = 8.75f;
    private static final float LETTER_WIDTH_MULTIPLIER = 1f;
    private static final float LINE_SPACING_MULTIPLIER = 1.5f;

    public VisionChartView(Context context) {
        super(context);
        init();
    }

    public VisionChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public VisionChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        float startX = width / 2f;
        float startY = 100;

        Random random = new Random();

        for (int i = 0; i < LINE_COUNT; i++) {
            String snellenFraction = SNELLEN_FRACTIONS.get(i);
            float fontSize = SIZE_20_20_MM * (200 / Integer.parseInt(snellenFraction.split("/")[1]));
            paint.setTextSize(fontSize);

            // 计算字母数量
            int letterCount = i + 1;
            if (i >= 5) {
                letterCount = 8 + (i - 5);
            }

            // 随机选择字母
            List<String> lineSymbols = new ArrayList<>();
            for (int j = 0; j < letterCount; j++) {
                lineSymbols.add(SYMBOLS.get(random.nextInt(SYMBOLS.size())));
            }
            Collections.shuffle(lineSymbols);

            // 计算字母间距
            float letterWidth = paint.measureText("E");
            float lineWidth = letterWidth * letterCount + letterWidth * (letterCount - 1) * LETTER_WIDTH_MULTIPLIER;
            float lineStartX = startX - lineWidth / 2;

            // 绘制视力等级标注
            canvas.drawText(snellenFraction, startX, startY, paint);
            startY += fontSize * 1.2;

            // 绘制字母
            for (String symbol : lineSymbols) {
                canvas.drawText(symbol, lineStartX, startY, paint);
                lineStartX += letterWidth * (1 + LETTER_WIDTH_MULTIPLIER);
            }

            startY += fontSize * LINE_SPACING_MULTIPLIER;
        }
    }
}