package com.truicompany.trui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;

import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.truicompany.trui.controlls.RemoteControlManager;
import com.truicompany.trui.utils.Config21_5JsonParser;
import com.truicompany.trui.utils.ConfigstanParse;
import com.truicompany.trui.utils.SharedPreferencesUtil;
import org.json.JSONException;

import java.io.File;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class page2 extends AppCompatActivity implements RemoteControlManager.RemoteControlListener, RemoteControlManager.ExtendedRemoteControlListener {
	private RelativeLayout myrelaLayout;
	private List<String> list;
	private int index = 0;
	private String common = "";
	private RemoteControlManager remoteControlManager;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.activity_page2);

		Log.e("start", "page2");
		myrelaLayout = findViewById(R.id.pageLayout);
		remoteControlManager = new RemoteControlManager(this, this);

		//一级目录 meun1  三排 试标.
		//耳机目录 meun2 新横一排
		//C:\Users\Administrator\Documents\MuMu共享文件夹\trui\landscape\三排\1.0米\C
		//C:\Users\Administrator\Documents\MuMu共享文件夹\trui\landscape\视标\新横一排\1.0米\0.1
		list = new ArrayList<>();
		loadImagesAsync();
	}

	private void addImageToLayout(Bitmap bitmap) {
		View view = LayoutInflater.from(this).inflate(R.layout.imgs, myrelaLayout, false);
		ImageView imageView = view.findViewById(R.id.imgs);
		imageView.setImageBitmap(bitmap);
		myrelaLayout.addView(view);
	}

	private void loadImagesAsync()  {


		common = ConfigstanParse.getInstance().getBgUrl((String) SharedPreferencesUtil.getData("meun1","三排"));
		Log.e("common",common);
		//读取文件夹下所有文件
		File file = new File(getExternalFilesDir(null) +common);
		File[] files = file.listFiles();
		if (files == null || files.length == 0) {
			return;
		}
		Arrays.sort(files, (f1, f2) -> Collator.getInstance(Locale.CHINA).compare(f1.getName(), f2.getName()));
		for (File file1 : files) {
			Log.e("file1",file1.getName());
			list.add(file1.getName());
		}
		index = 0;
		setImg(common,index);

	}

	private void setImg(String common,int index){
		myrelaLayout.removeAllViews();
		Bitmap bitmap = BitmapFactory.decodeFile(getExternalFilesDir(null) +common + "/" + list.get(index));
		addImageToLayout(bitmap);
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
		Log.e("index",index+"");
		if(index>=1){
			index--;
			setImg(common,index);
		}
	}

	@Override
	public void onDownPressed() {
		Log.e("index",index+"");
		if(index<list.size()-1){
			index++;
			setImg(common,index);
		}else {

		}
	}

	@Override
	public void onLeftPressed() {

	}

	@Override
	public void onRightPressed() {

	}

	@Override
	public void onEnterPressed() {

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
}