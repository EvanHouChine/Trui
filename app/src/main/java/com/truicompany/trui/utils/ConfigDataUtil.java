package com.truicompany.trui.utils;

import android.content.res.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ConfigDataUtil {

    /**
     * 记录的行数
     */
    public static List<Integer> rowNum;


    public static Map<String,Object> findBtnId(Map<String, Object> configMap,int btn){
        if (configMap == null) return null;

        // 从Map中获取"pages"列表（需类型转换）
        List<Map<String, Object>> pages = (List<Map<String, Object>>) configMap.get("pages");
        if (pages == null) return null;

        for (Map<String, Object> page : pages) {
            if ( Objects.equals(String.valueOf(btn), page.get("btnId"))){
                return page;
            }
        }
        return null;
    }

    /**
     * 查找isMain=true的页面（Map版本）
     * @param configMap 配置数据Map
     * @return 主页面Map，如果没有找到则返回null
     */
    public static Map<String, Object> findMainPage(Map<String, Object> configMap) {
        if (configMap == null) return null;

        // 从Map中获取"pages"列表（需类型转换）
        List<Map<String, Object>> pages = (List<Map<String, Object>>) configMap.get("pages");
        if (pages == null) return null;

        for (Map<String, Object> page : pages) {
            // 从Map中获取"home"属性（需类型转换）
            if (Boolean.TRUE.equals(page.get("ishome"))) {
                return page;
            }
        }
        return null;
    }


    public static String getMainResolutionJuliUrl(Map<String, Object> configMap) {
        List<Map<String, Object>> resolutions = (List<Map<String, Object>>) configMap.get("commonResolutions");
        if (resolutions == null) return "";

        for (Map<String, Object> res : resolutions) {
            Map<String, Object> orientations = (Map<String, Object>) res.get("orientations");
            if (orientations == null) continue;

            Map<String, Object> portrait = (Map<String, Object>) orientations.get("portrait");
            Map<String, Object> landscape = (Map<String, Object>) orientations.get("landscape");
            if ((portrait != null && Boolean.TRUE.equals(portrait.get("ishome"))) ||
                    (landscape != null && Boolean.TRUE.equals(landscape.get("ishome")))) {
                String juliUrl = (String) res.get("juliUrl");
                return juliUrl != null ? juliUrl : "";
            }
        }
        return "";
    }


    /**
     * 查找isMain=true的分辨率（Map版本）
     * @param configMap 配置数据Map
     * @return 主分辨率Map，如果没有找到则返回null
     **/
    public static Map<String, Object> findMainResolution(Map<String, Object> configMap) {
        if (configMap == null) return null;

        // 从Map中获取"commonResolutions"列表
        List<Map<String, Object>> resolutions = (List<Map<String, Object>>) configMap.get("commonResolutions");
        if (resolutions == null) return null;

        for (Map<String, Object> resolution : resolutions) {
            // 获取"orientations"子Map
            Map<String, Object> orientations = (Map<String, Object>) resolution.get("orientations");
            if (orientations == null) continue;

            // 获取portrait和landscape子Map
            Map<String, Object> portrait = (Map<String, Object>) orientations.get("portrait");
            Map<String, Object> landscape = (Map<String, Object>) orientations.get("landscape");

            // 修正逻辑：使用&&确保检查子属性（原||为逻辑错误）
            if ((portrait != null && Boolean.TRUE.equals(portrait.get("ishome"))) ||
                    (landscape != null && Boolean.TRUE.equals(landscape.get("ishome")))) {
                return resolution;
            }
        }
        return null;
    }

    /**
     * 获取isMain=true对应的points列表（Map版本）
     * @param configMap 配置数据Map
     * @param orientation 屏幕方向配置
     * @return 主points列表，如果没有找到则返回null
     */
    public static List<Map<String, Object>> getMainPoints(Map<String, Object> configMap, int orientation) {
        if (configMap == null || orientation == 0) return null;

        // 1. 先查找主页面的points
        /*Map<String, Object> mainPage = findMainPage(configMap);
        if (mainPage != null) {
            return findPointsForPage(configMap, orientation);
        }*/

        // 2. 未找到主页面时查找主分辨率的points
        Map<String, Object> mainResolution = findMainResolution(configMap);
        if (mainResolution != null) {
            return getPointsFromResolution(mainResolution, orientation);
        }

        return null;
    }

    /**
     * 辅助方法：从分辨率Map获取points（拆分独立方法）
     */
    private static List<Map<String, Object>> getPointsFromResolution(Map<String, Object> resolution, int orientation) {
        if (resolution == null) return null;

        Map<String, Object> orientations = (Map<String, Object>) resolution.get("orientations");
        if (orientations == null) return null;

        // 记录行数（portrait方向的rowNum）
        Map<String, Object> portrait = (Map<String, Object>) orientations.get("portrait");
        if (portrait != null) {
            rowNum = (List<Integer>) portrait.get("rowNum");
        }

        // 根据屏幕方向返回对应points
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            Map<String, Object> landscape = (Map<String, Object>) orientations.get("landscape");
            return (List<Map<String, Object>>) (landscape != null ? landscape.get("points") : null);
        } else {
            return (List<Map<String, Object>>) (portrait != null ? portrait.get("points") : null);
        }
    }

    /**
     * 辅助方法：根据pageType查找对应的points列表（Map版本）
     */
    private static List<Map<String, Object>> findPointsForPage(Map<String, Object> configMap, int orientation) {
        Map<String, Object> mainResolution = findMainResolution(configMap);
        return getPointsFromResolution(mainResolution, orientation);
    }

    /**
     * 查找isMain=true的完整路径（Map版本）
     */
    public static String findMainUrl(Map<String, Object> configMap) {
        if (configMap == null) return null;

        // 1. 先查找主页面路径
        Map<String, Object> mainPage = findMainPage(configMap);
        if (mainPage != null) {
            String subUrl = (String) mainPage.get("subUrl");
            String juliUrl = subUrl + findJuliUrlForPage(configMap, subUrl);
            String baseUrl = (String) configMap.get("baseUrl");
            return baseUrl + juliUrl;
        }

        // 2. 未找到主页面时查找主分辨率路径
        Map<String, Object> mainResolution = findMainResolution(configMap);
        if (mainResolution != null) {
            String baseUrl = (String) configMap.get("baseUrl");
            String juliUrl = (String) mainResolution.get("juliUrl");
            String orientationPath = (configMap.get("configuration") instanceof Configuration config) ?
                    (config.orientation == Configuration.ORIENTATION_LANDSCAPE ? "/landscape" : "/portrait") : "";
            return baseUrl + juliUrl + orientationPath;
        }

        return null;
    }

    // 辅助方法：根据pageType查找对应的juliUrl（Map版本）
    private static String findJuliUrlForPage(Map<String, Object> configMap, String pageType) {
        Map<String, Object> mainResolution = findMainResolution(configMap);
        return mainResolution != null ? (String) mainResolution.get("juliUrl") : "";
    }
}
