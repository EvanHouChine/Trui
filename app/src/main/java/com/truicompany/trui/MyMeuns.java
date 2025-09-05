package com.truicompany.trui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.widget.ImageView;

import android.widget.RelativeLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.truicompany.trui.controlls.RemoteControlManager;
import com.truicompany.trui.utils.Config21_5JsonParser;
import com.truicompany.trui.utils.ConfigstanParse;
import com.truicompany.trui.utils.LogUtils;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

import static com.truicompany.trui.controlls.RemoteControlManager.*;

public class MyMeuns extends AppCompatActivity implements RemoteControlManager.RemoteControlListener, RemoteControlManager.ExtendedRemoteControlListener {
    ImageView myimgs;
    ImageView hands;
    private RemoteControlManager remoteControlManager;
    private JSONArray points = new JSONArray();

    private List<Integer> rowNumList = new ArrayList<>();
    private int currentIndex = 0;

    private String commons = "";

    private String setMianThis = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mymeuns);
        Log.e("start", "meun");
        myimgs = findViewById(R.id.myimgs);
        hands = findViewById(R.id.myhandsmeun);
        remoteControlManager = new RemoteControlManager(this, this);
        String oritaions = Config21_5JsonParser.getInstance().getOritaions();
        if("portrait/".equals(oritaions)){

            Intent intent = getIntent();
            switch (intent.getIntExtra("position", 0)) {
                case 1 -> {
                    myimgs.setImageResource(R.drawable.meun2_portrait);
                    init(1);
                }
                default -> {
                    myimgs.setImageResource(R.drawable.meun4);
                    init(0);
                }
            }

        }else {
            Intent intent = getIntent();
            switch (intent.getIntExtra("position", 0)) {
                case 1 -> {
                    myimgs.setImageResource(R.drawable.meun2_landscape);
                    init(1);
                }
                case 2 -> {
                    myimgs.setImageResource(R.drawable.meun3);
                    init(2);
                }
                default ->  {
                    myimgs.setImageResource(R.drawable.meun1);
                    init(0);
                }

            }
        }



    }

    private void init(int j){
        JSONObject normalMeun = ConfigstanParse.getInstance().getNormalMeun(j);
        //sLog.d("", "init: " + normalMeun.toJSONString() + "  " + points.size() + "  " + rowNumList.size() + "  " + currentIndex);
        JSONArray standColum = normalMeun.getJSONArray("standColum");
        for (int i = 0; i < standColum.size(); i++) {
            rowNumList.add(standColum.getIntValue(i));
        }
        points = normalMeun.getJSONArray("points");

        updateHands(points.getJSONObject(0));
    }

    private void updateHands(JSONObject point) {
        if (point == null || hands == null) return;
        hands.post(() -> {
            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) hands.getLayoutParams();
            Integer x = (Integer) point.get("x");
            Integer y = (Integer) point.get("y");
            if (x != null && y != null) {
                params.leftMargin = x;
                params.topMargin = y ;
                hands.setLayoutParams(params);
            }
        });

     Config21_5JsonParser.getInstance().setMain(point.getString("clickUrl"));
        setMianThis = point.getString("clickUrl");
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        return remoteControlManager.handleKeyEvent(event.getKeyCode(), event);
    }

    @Override
    public void onNumberPressed(int number) {

    }

    @Override
    public boolean onCustomKeyPressed(int keyCode) {
        return false;
    }

    @Override
    public void onUpPressed() {
        if (!points.isEmpty()) {
            JSONObject newPoint = setCurrentPoint(currentIndex, KEY_UP);
            updateHands(newPoint);
        }
    }

    @Override
    public void onDownPressed() {
        if (!points.isEmpty()) {
            JSONObject newPoint = setCurrentPoint(currentIndex, KEY_DOWN);
            updateHands(newPoint);
        }
    }

    @Override
    public void onLeftPressed() {
        if (!points.isEmpty()) {
            JSONObject newPoint = setCurrentPoint(currentIndex, KEY_LEFT);
            updateHands(newPoint);
        }
    }

    @Override
    public void onRightPressed() {
        if (!points.isEmpty()) {
            JSONObject newPoint = setCurrentPoint(currentIndex, KEY_RIGHT);
            updateHands(newPoint);
        }
    }

    @Override
    public void onEnterPressed() {
        switch (setMianThis){
            case "E/":
            case "儿童/":
            case "C/":
            case "英文/":
            case "数字/":
            case "E":
            case "儿童":
            case "C":
            case "英文":
            case "数字":
                Intent intent = new Intent(this, page3.class);
                intent.putExtra("position", -1);
                startActivity(intent);
                break;
        }
    }

    @Override
    public void onMenuPressed() {

    }

    @Override
    public void onResetPressed() {

    }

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

    private List<Integer> getRowNumList() throws JSONException {
        return rowNumList;
    }


}