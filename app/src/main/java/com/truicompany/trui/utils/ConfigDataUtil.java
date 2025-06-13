package com.truicompany.trui.utils;

import android.content.res.Configuration;

import com.truicompany.trui.model.*;

import java.util.List;

public class ConfigDataUtil {

    /**
     * 记录的行数
     */
    public static List<Integer> rowNum;

    /**
     * 查找isMain=true的页面
     * @param config 配置数据
     * @return 主页面，如果没有找到则返回null
     */
    public static Page findMainPage(Configs config) {
        for (Page page : config.getPages()) {
            if (page.getHome()) {
                return page;

            }
        }
        return null;
    }

    /**
     * 查找isMain=true的分辨率
     * @param config 配置数据
     * @return 主分辨率，如果没有找到则返回null
     **/
    public static CommonResolution findMainResolution(Configs config) {
        if (config == null) {
            return null;
        }


        for (CommonResolution commonResolutions : config.getCommonResolutions()) {
            Orientations orientations = commonResolutions.getOrientations();
            if (orientations != null || orientations.getPortrait().getHome() || orientations.getLandscape().getHome()) {
                return commonResolutions;
            }
        }


        return null; // 如果没有找到任何isMain=true的配置
    }

    /**
     * 获取isMain=true对应的points列表
     * @param config 配置数据
     * @return 主页面的points列表，如果没有找到则返回null
     */
    public static List<Point> getMainPoints(Configs config, Configuration configuration) {
        if (config == null) {
            return null;
        }

        // 1. 先在pages中查找isMain=true的页面
        for (Page page : config.getPages()) {
            if (page.getHome()) {
                // 获取对应的juliUrl的points
                return findPointsForPage(config, configuration);
            }
        }

        // 2. 如果在pages中没找到，再在commonResolutions中查找
        /*for (Resolution resolution : config.getCommonResolutions()) {
            if (resolution.getOrientations().getPortrait().isMain()) {
                return resolution.getOrientations().getPortrait().getPoints();
            }
        }*/

        return null; // 如果没有找到任何isMain=true的配置
    }

    /**
     *  辅助方法：根据pageType查找对应的points列表
     * @param config 配置数据
     * @return 对应的points列表，如果没有找到则返回null
     */
    private static List<Point> findPointsForPage(Configs config, Configuration configuration) {
        for (CommonResolution commonResolutions : config.getCommonResolutions()) {
            if (commonResolutions.getOrientations().getPortrait().getHome() || commonResolutions.getOrientations().getLandscape().getHome()) {
                rowNum = commonResolutions.getOrientations().getPortrait().getRowNum();
                if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                    return commonResolutions.getOrientations().getLandscape().getPoints();
                }else {
                    return commonResolutions.getOrientations().getPortrait().getPoints();
                }

            }
        }
        return null;
    }
    /**
     * 查找isMain=true的完整路径
     */
    public static String findMainUrl(Configs config) {
        if (config == null) {
            return null;
        }

        // 1. 先在pages中查找isMain=true的页面
        for (Page page : config.getPages()) {
            if (page.getHome()) {
                // 获取对应的juliUrl
                String juliUrl = findMainPage(config).getSubUrl() + findJuliUrlForPage(config, page.getSubUrl());
                return config.getBaseUrl() + juliUrl;
            }
        }

        // 2. 如果在pages中没找到，再在commonResolutions中查找
        /*for (Resolution resolution : config.getCommonResolutions()) {
            if (resolution.getOrientations().getPortrait().isMain()) {
                return config.getBaseUrl() + resolution.getJuliUrl() + "/portrait";
            }
        }*/

        return null; // 如果没有找到任何isMain=true的配置
    }

    // 辅助方法：根据pageType查找对应的juliUrl
    private static String findJuliUrlForPage(Configs config, String pageType) {
        for (CommonResolution commonResolutions : config.getCommonResolutions()) {
            if (commonResolutions.getOrientations().getPortrait().getHome() || commonResolutions.getOrientations().getLandscape().getHome()) {
                return commonResolutions.getJuliUrl();
            }
        }
        return "";
    }
}
