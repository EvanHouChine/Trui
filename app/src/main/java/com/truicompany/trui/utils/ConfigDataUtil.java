package com.truicompany.trui.utils;

import android.content.res.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ConfigDataUtil {

    /** 记录的行数 */
    public static List<Integer> rowNum;

    public static Map<String,Object> findBtnId(Map<String, Object> configMap, int btn){
        if (configMap == null) return null;

        List<Map<String, Object>> pages = (List<Map<String, Object>>) configMap.get("pages");
        if (pages == null) return null;

        for (Map<String, Object> page : pages) {
            if (Objects.equals(String.valueOf(btn), page.get("btnId"))){
                return page;
            }
        }
        return null;
    }

    public static Map<String, Object> findMainPage(Map<String, Object> configMap) {
        if (configMap == null) return null;

        List<Map<String, Object>> pages = (List<Map<String, Object>>) configMap.get("pages");
        if (pages == null) return null;

        for (Map<String, Object> page : pages) {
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

    public static Map<String, Object> findMainResolution(Map<String, Object> configMap) {
        if (configMap == null) return null;

        List<Map<String, Object>> resolutions = (List<Map<String, Object>>) configMap.get("commonResolutions");
        if (resolutions == null) return null;

        for (Map<String, Object> resolution : resolutions) {
            Map<String, Object> orientations = (Map<String, Object>) resolution.get("orientations");
            if (orientations == null) continue;

            Map<String, Object> portrait = (Map<String, Object>) orientations.get("portrait");
            Map<String, Object> landscape = (Map<String, Object>) orientations.get("landscape");

            if ((portrait != null && Boolean.TRUE.equals(portrait.get("ishome"))) ||
                    (landscape != null && Boolean.TRUE.equals(landscape.get("ishome")))) {
                return resolution;
            }
        }
        return null;
    }

    public static List<Map<String, Object>> getMainPoints(Map<String, Object> configMap, int orientation) {
        if (configMap == null || orientation == 0) return null;

        Map<String, Object> mainResolution = findMainResolution(configMap);
        if (mainResolution != null) {
            return getPointsFromResolution(mainResolution, orientation);
        }

        return null;
    }

    private static List<Map<String, Object>> getPointsFromResolution(Map<String, Object> resolution, int orientation) {
        if (resolution == null) return null;

        Map<String, Object> orientations = (Map<String, Object>) resolution.get("orientations");
        if (orientations == null) return null;

        Map<String, Object> portrait = (Map<String, Object>) orientations.get("portrait");
        if (portrait != null) {
            rowNum = (List<Integer>) portrait.get("rowNum");
        }

        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            Map<String, Object> landscape = (Map<String, Object>) orientations.get("landscape");
            return (List<Map<String, Object>>) (landscape != null ? landscape.get("points") : null);
        } else {
            return (List<Map<String, Object>>) (portrait != null ? portrait.get("points") : null);
        }
    }

    public static String findMainUrl(Map<String, Object> configMap) {
        if (configMap == null) return null;

        Map<String, Object> mainPage = findMainPage(configMap);
        if (mainPage != null) {
            String subUrl = (String) mainPage.get("subUrl");
            String juliUrl = subUrl + findJuliUrlForPage(configMap, subUrl);
            String baseUrl = (String) configMap.get("baseUrl");
            return baseUrl + juliUrl;
        }

        Map<String, Object> mainResolution = findMainResolution(configMap);
        if (mainResolution != null) {
            String baseUrl = (String) configMap.get("baseUrl");
            String juliUrl = (String) mainResolution.get("juliUrl");
            return baseUrl + juliUrl;
        }

        return null;
    }

    private static String findJuliUrlForPage(Map<String, Object> configMap, String pageType) {
        Map<String, Object> mainResolution = findMainResolution(configMap);
        return mainResolution != null ? (String) mainResolution.get("juliUrl") : "";
    }
}