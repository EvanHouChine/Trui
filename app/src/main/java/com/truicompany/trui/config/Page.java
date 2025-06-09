package com.truicompany.trui.config;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

// 页面实体类
@Data
public class Page {
    // Getters 和 Setters
    private String pageType;
    private String subUrl;
    private int btnId;
    private boolean isMain;

}
