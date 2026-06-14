package com.truicompany.trui;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class MyMeuns extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mymeuns);
        ImageView myimgs = findViewById(R.id.myimgs);
        myimgs.setImageResource(R.drawable.a27meun);
    }
}
