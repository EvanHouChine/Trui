package com.truicompany.trui.model;

import com.alibaba.fastjson2.annotation.JSONField;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class Configs implements Serializable {
    // Getter/Setter（必须）
    // 显式指定 JSON 字段名（假设 JSON 中键为 "baseUrl"）
    @JSONField(name = "baseUrl", ordinal = 1)
    private String baseUrl;

    // 显式指定 JSON 字段名（假设 JSON 中键为 "pages"）
    @JSONField(name = "pages", ordinal = 2)
    private List<Page> pages;

    // 显式指定 JSON 字段名（假设 JSON 中键为 "commonResolutions"）
    @JSONField(name = "commonResolutions", ordinal = 3)
    private List<CommonResolution> commonResolutions;

    // 无参构造（必须）
    public Configs() {}

}