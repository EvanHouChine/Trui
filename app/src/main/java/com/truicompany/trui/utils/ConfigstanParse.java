package com.truicompany.trui.utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class ConfigstanParse {

    private static volatile ConfigstanParse configs;

    public static ConfigstanParse getInstance() {
        if (configs == null) {
            synchronized (ConfigstanParse.class) {
                if (configs == null) {
                    configs = new ConfigstanParse();
                }
            }
        }
        return configs;
    }

    @Getter
    private JSONObject configJson;

    @Getter
    @Setter
    private String oritaions = "portrait/";

    private String bgUrl;


    private Context context;


    public void init(Context context) throws IOException, JSONException {
        this.context = context;
        String baseJson = loadJsonFromAssets(context);
        this.configJson = JSONObject.parseObject(baseJson);
    }

    /**
     * 从 assets 目录加载 JSON 文件内容
     *
     * @param context 上下文对象
     * @return JSON 文件内容的字符串
     * @throws IOException 读取文件时发生错误
     */
    private String loadJsonFromAssets(Context context){
        AssetManager assetManager = context.getAssets();
        try (
                InputStream in = assetManager.open("TTT/standard4ico.json");
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
         {
             StringBuilder sb = new StringBuilder();
             String line;
             while ((line = reader.readLine()) != null) {
                 sb.append(line);
             }
            return sb.toString();
        } catch (IOException e) {
            Log.e("ConfigLoader", "重置配置文件失败: " + e.getMessage());
        }
        return "";
    }

    public String getDIr_name(int i) {
        return configJson.getJSONArray("directory_name").getString(i);
    }


    public String getDIr_s_d_name(int i) {
        return configJson.getJSONArray("standard_sub_directory_name").getString(i);
    }

    public String getMeters(){
        return Config21_5JsonParser.getInstance().getMeters();
    }

    public String getMain(){
        return Config21_5JsonParser.getInstance().getMain();
    }


    public String gets_d_temp(int i) {
        return configJson.getJSONArray("standard_distance_template").getString(i);
    }

    public String getBgUrl(String meun1) {
        return "/trui/"+Config21_5JsonParser.getInstance().getOritaions() + meun1 +"/"+getMeters() + getMain();
    }
    public String getBgUrl2(String meun1,String meun2) {
        return "/trui/"+Config21_5JsonParser.getInstance().getOritaions() + meun1 +"/"+meun2 +"/"+getMeters() ;
    }

    public JSONObject getNormalMeun(int i){
        if("portrait/".equals(Config21_5JsonParser.getInstance().getOritaions())){
            switch (i){

                case 1:      return configJson.getJSONObject("meunpoints").getJSONObject("portrait_menu2");
                default:      return configJson.getJSONObject("meunpoints").getJSONObject("portrait_menu");
            }

        }else {
            switch (i){
                case 0:
                case 1:      return configJson.getJSONObject("meunpoints").getJSONObject("landscape_menu2");
                default:      return configJson.getJSONObject("meunpoints").getJSONObject("landscape_menu");
            }

        }
    }

    public String getKeyMeuns(int number){
        String key = number+"";
        switch (key){
            case "----" : return key;
            case "目录" : return key;
            case "设置" : return key;
            case "红绿色" : return key;

        }
        String keymeun = configJson.getJSONObject("keymeun").getString(key);
        return "/trui/" + Config21_5JsonParser.getInstance().getOritaions() + "视标/" +keymeun ;
    }
    public String getKeyMeunsStr(int number){
        return configJson.getJSONObject("keymeun").getString(number+"");
          }
}