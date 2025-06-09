package com.truicompany.trui.config;

import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

// 根实体类
@Data
public class ConfigData {
    // Getters 和 Setters
    private String baseUrl;
    private List<Page> pages;
    private List<Resolution> commonResolutions;

}

