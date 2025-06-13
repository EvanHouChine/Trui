package com.truicompany.trui.model;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class Page implements Serializable {
    // 假设 JSON 中键为 "pageType"
    @JSONField(name = "pageType", ordinal = 1)
    private String pageType;

    // 假设 JSON 中键为 "subUrl"
    @JSONField(name = "subUrl", ordinal = 2)
    private String subUrl;

    // 假设 JSON 中键为 "isHome"
    @JsonProperty("ishome")
    @JSONField(name = "ishome", ordinal = 3)
    private boolean home;

    // 假设 JSON 中键为 "btnId"
    @JSONField(name = "btnId", ordinal = 4)
    private String btnId;

    public boolean getHome() {
        return home;
    }

    public void setHome(boolean home) {
        this.home = home;
    }

}