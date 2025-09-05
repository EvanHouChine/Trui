package com.truicompany.trui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.appcompat.app.AppCompatActivity;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.truicompany.trui.controlls.RemoteControlManager;
import com.truicompany.trui.utils.*;
import org.json.JSONException;

import java.io.File;
import java.text.Collator;
import java.util.*;

import static com.truicompany.trui.controlls.RemoteControlManager.*;

public class page3 extends AppCompatActivity implements RemoteControlManager.RemoteControlListener, RemoteControlManager.ExtendedRemoteControlListener {

	private List<String> list;
	private int index = 0;
	private String common = "";

	private ImageView imgpage3;

	private String oritaions = Config21_5JsonParser.getInstance().getOritaions();
	private RemoteControlManager remoteControlManager;

	private JSONArray points = new JSONArray();

	private boolean isBackMenu = false;

	private int currentIndex = 0;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.activity_page3);
		Log.e("start", "page3");

		imgpage3 = findViewById(R.id.imgpage3);

		remoteControlManager = new RemoteControlManager(this, this);

		//一级目录 meun1  三排 试标.
		//耳机目录 meun2 新横一排
		//C:\Users\Administrator\Documents\MuMu共享文件夹\trui\landscape\三排\1.0米\C
		//C:\Users\Administrator\Documents\MuMu共享文件夹\trui\landscape\视标\新横一排\1.0米\0.1
		list = new ArrayList<>();

		Intent intent = getIntent();
		if(intent.getIntExtra("position", 2) == -1){
			isBackMenu = true;
			points = Config21_5JsonParser.getInstance().getPointsFromResolution();
			loadBigImage();
		}else {
			isBackMenu = false;
			String commons = intent.getStringExtra("common");
			if(commons == null) {
				common = Config21_5JsonParser.getInstance().getBigUrlPage3() + Config21_5JsonParser.getInstance().getMain();
			}else {
				common = Config21_5JsonParser.getInstance().getBigUrlPage3() + commons;
				if(commons.length() > 10){
					common = commons;
				}

			}

			loadImagesAsync();
		}


	}



	private void addImageToLayout(Bitmap bitmap) {
		imgpage3.setImageBitmap(bitmap);
	}

	private void loadImagesAsync() {


		Log.e("common", common);
		//读取文件夹下所有文件
		File file = new File(getExternalFilesDir(null) + common);
		File[] files = file.listFiles();
		if (files == null || files.length == 0) {
			return;
		}

		if(files[0].isDirectory()){
			return;
		}

		List<File> fileList = Arrays.asList(files);

		// 使用自定义比较器进行排序（从小到大）
		fileList.sort((f1, f2) -> {
            // 提取文件名中的数字部分进行比较
            String name1 = f1.getName();
            String name2 = f2.getName();

            // 移除非数字字符并转换为整数
            int num1 = Integer.parseInt(name1.replaceAll("\\D+", ""));
            int num2 = Integer.parseInt(name2.replaceAll("\\D+", ""));

            return Integer.compare(num1, num2);
        });

		for (File file1 : fileList) {
			Log.e("file1", file1.getName());
			list.add(file1.getName());
		}


		index = 0;
		setImg(common, index);

	}

	private void setImg(String common,int index){

		if(Config21_5JsonParser.getInstance().getOritaions().equals("landscape/")){
			addImageToLayout(ImageProcessor.processImage(this,0, getExternalFilesDir(null) +common +"/"+ list.get(index)));
		}else{
			addImageToLayout(ImageProcessor.processImage(this,90, getExternalFilesDir(null) +common +"/"+ list.get(index)));
			//rotateBitmap(bitmap,-90)
		}

	}


	@Override
	public void onNumberPressed(int number) {
		switch (number) {
			case KEYCODE_SFUN_8:
			case KEYCODE_SFUN_9:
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
				String keyMeuns = ConfigstanParse.getInstance().getKeyMeuns(number);
				if (keyMeuns.length() > 6) {
					//功能区
					common = keyMeuns;
					loadImagesAsync();
				}
			}
		}
	}

	@Override
	public boolean onCustomKeyPressed(int keyCode) {
		return false;
	}

	@Override
	public void onUpPressed() {
		if(isBackMenu){
			if (!points.isEmpty()) {
				JSONObject newPoint = setCurrentPoint(currentIndex, KEY_UP);
				loadBigImage();
			}
		}
	}

	@Override
	public void onDownPressed() {
		if(isBackMenu){
			if (!points.isEmpty()) {
				JSONObject newPoint = setCurrentPoint(currentIndex, KEY_DOWN);
				loadBigImage();
			}
		}
	}

	@Override
	public void onLeftPressed() {
		if(isBackMenu){
			if (!points.isEmpty()) {
				JSONObject newPoint = setCurrentPoint(currentIndex, KEY_LEFT);
				loadBigImage();
			}
			return;
		}
		if(index>=1){
			index--;
			setImg(common,index);
		}else{
			index = list.size()-1;
			setImg(common,index);
		}
	}

	@Override
	public void onRightPressed() {
		if(isBackMenu){
			if (!points.isEmpty()) {
				JSONObject newPoint = setCurrentPoint(currentIndex, KEY_RIGHT);
				loadBigImage();
			}
			return;
		}
		if(index<list.size()-1){
			index++;
			setImg(common,index);
		}else {
			index = 0;
			setImg(common,index);
		}
	}

	@Override
	public void onEnterPressed() {

	}

	/**
	 * 加载大图，根据当前选中的点信息获取大图路径并解码显示。
	 */
	private void loadBigImage() {

		JSONObject currentPoint = points.getJSONObject(currentIndex);
		// 使用 Config21_5JsonParser 获取背景图片路径
		String clickUrl = (String) currentPoint.get("clickUrl");
		if(clickUrl.length()<6){

		}else {
			String bgUrl = Config21_5JsonParser.getInstance().getBigUrl();
			LogUtils.e("loadBigImage: " + bgUrl + clickUrl);

			Bitmap bitmap = BitmapFactory.decodeFile(getExternalFilesDir(null) + bgUrl + clickUrl);
			if(bitmap == null)return;
			if(oritaions.equals("portrait/")){
				Bitmap rotatedBitmap = ImageProcessor.processImage(this,90, getExternalFilesDir(null) + bgUrl + clickUrl);
				imgpage3.setImageBitmap(rotatedBitmap);
			}else{
				imgpage3.setImageBitmap(bitmap);
			}
		}


//        lin_hp.setVisibility(View.VISIBLE);
	}

	@Override
	public void onMenuPressed() {

	}

	@Override
	public void onResetPressed() {

	}

	@Override
	public boolean dispatchKeyEvent(KeyEvent event) {
		return remoteControlManager.handleKeyEvent(event.getKeyCode(), event);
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
		return Config21_5JsonParser.getInstance().getRowNumList(oritaions);
	}

	/**
	 * 更新手型图标的位置，根据传入的点信息设置手型图标的边距。
	 *
	 * @param point 包含位置信息的点对象
	 */



}