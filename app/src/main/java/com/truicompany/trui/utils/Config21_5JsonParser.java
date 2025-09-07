package com.truicompany.trui.utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;
import com.alibaba.fastjson.*;



import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

public class Config21_5JsonParser {

    private static volatile Config21_5JsonParser configs;

    public static Config21_5JsonParser getInstance() {
        if (configs == null) {
            synchronized (Config21_5JsonParser.class) {
                if (configs == null) {
                    configs = new Config21_5JsonParser();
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




    private Context context;

    private String setMain ;
    private String setMeters;


    public void init(Context context) {
        this.context = context;
        String baseJson = loadJsonFromAssets(context);
        //sLog.e("Config21_5JsonParser", "init: " + baseJson);
        this.configJson = JSONObject.parseObject(baseJson);
        Log.e("ConfigLoader", "init: " + configJson);
    }

    /**
     * 从 assets 目录加载 JSON 文件内容
     *
     * @param context 上下文对象
     * @return JSON 文件内容的字符串
     * @throws IOException 读取文件时发生错误
     */
    private String loadJsonFromAssets(Context context){

        String config21 = (String) SharedPreferencesUtil.getData("config21", "");
        if(config21.length() > 30){
            return config21;
        }
        AssetManager assetManager = context.getAssets();
        try (
                InputStream in = assetManager.open("TTT/config21.5.json");
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
        {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            Log.e("ConfigLoader", "重置配置文件失败: " + sb);
            return sb.toString();
        } catch (IOException e) {
            Log.e("ConfigLoader", "重置配置文件失败: " + e.getMessage());
        }
        return "";
    }
    //    private String loadJsonFromAssets(Context context) throws IOException {
//        InputStream is = new FileInputStream(ConfigLoader.loadConfig(context));
//        int size = is.available();
//        byte[] buffer = new byte[size];
//        is.read(buffer);
//        is.close();
//        return new String(buffer, "UTF-8");
//    }


    private boolean saveJsonToDir() {
      return   SharedPreferencesUtil.putData("config21", JSONObject.toJSONString(configJson));
    }

    public boolean updateWorkMeters(String meters) {
        //Log.e("Config21_5JsonParser", "updateWorkMeters: " + meters);
        setMeters = meters;
        configJson.put("setMeters", meters);
        return saveJsonToDir();
    }

    public boolean updatePages(String pages) {
        setMain = pages;
        configJson.put("setMainName", pages);
        return saveJsonToDir();
    }

    public JSONArray getdir() {
        return configJson.getJSONArray("mainDirectories");
    }

    /**
     * 获取 baseUrl
     *
     * @return baseUrl 字符串
     * @ 解析 JSON 时发生错误
     */
    public String getBaseUrl()  {
        return "/trui/";
    }

    public String getMeters()  {
        if(setMeters == null) {
            setMeters = configJson.getString("setMeters" ) ;
        }

        return setMeters + "/";
    }


    public String getpointImg()  {
        return configJson.getString("pointsImg");
    }

    public String getMain()  {
        if(setMain == null) {
            setMain = configJson.getString("setMainName" ) ;
        }
        //Log.e("Config21_5JsonParser", "getMain: " + setMain);
        return setMain + "/";
    }

    public void setMain(String main) {
        Log.e("Config21_5JsonParser", "setMain: ---" + main);
        setMain = main;
    }


    //Common
    public String getCommonUrl() {
        return getBaseUrl() + oritaions + getMeters() +  getMain() + getpointImg();
    }

    public String getBigUrl() {
        return getBaseUrl() + oritaions + "视标/单图/" + getMeters()+  getMain();
    }

    public String getBigUrlE() {
        //\trui\portrait\5.5米\对比度\0.1
        return getBaseUrl() + oritaions  + getMeters()+  "对比度";
    }

    public String getBigUrlPage3() {
        return getBaseUrl() + oritaions + "视标/" ;
    }




    public ArrayList<String> getworkMeters() {
        JSONArray jsonArray = configJson.getJSONArray("distance_template");
        ArrayList<String> list = new ArrayList();
        for (int i = 0; i < jsonArray.size(); i++) {
            list.add(jsonArray.getString(i));
        }
        return list;
    }


    /**
     * 查找主分辨率的 JSONObject
     *
     * @return 主分辨率的 JSONObject，如果没有找到则返回 null
     * @ 解析 JSON 时发生错误
     */
    private JSONObject findMainResolution()  {
        JSONArray resolutionsArray = configJson.getJSONArray("commonResolutions");
        for (int i = 0; i < resolutionsArray.size(); i++) {
            JSONObject resObj = resolutionsArray.getJSONObject(i);
            JSONObject orientations = resObj.getJSONObject("orientations");
            JSONObject portrait = orientations.getJSONObject("portrait");
            JSONObject landscape = orientations.getJSONObject("landscape");
            if ((portrait != null && portrait.getBoolean("ishome")) ||
                    (landscape != null && landscape.getBoolean("ishome"))) {
                return resObj;
            }
        }
        return null;
    }


    public JSONArray getPointsFromResolution()  {

        JSONArray resolutionsArray = configJson.getJSONArray("points");
        //Log.d("oritaions", "getPointsFromResolution: "+oritaions);
        if (oritaions.equals("portrait/")) {
            JSONObject o = resolutionsArray.getJSONObject(0);
            JSONArray portrait = o.getJSONArray("portrait");
            //Log.d("portrait", "getPointsFromResolution: portrait:"+portrait);
            return portrait;
        }else {
            JSONObject o = resolutionsArray.getJSONObject(1);
            JSONArray landscape = o.getJSONArray("landscape");
            //Log.d("landscape", "getPointsFromResolution: landscape:"+landscape);
            return landscape;
        }


    }

    public List<Integer> getRowNumList(String oritaions)  {
        if (oritaions.equals("portrait/")) {
            JSONArray standRowNum = configJson.getJSONArray("standRowNum");
            List<Integer> list = new ArrayList<>();
            for (int i = 0; i < standRowNum.size(); i++) {
                list.add(standRowNum.getIntValue(i));
            }
            return list;
        }else {
            JSONArray standRowNum = configJson.getJSONArray("standColum");
            List<Integer> list = new ArrayList<>();
            for (int i = 0; i < standRowNum.size(); i++) {
                list.add(standRowNum.getIntValue(i));
            }
            return list;
        }
    }
}
