package com.truicompany.trui.model;


import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class Portrait implements Serializable {


    @JsonProperty("ishome")
    @JSONField(name = "ishome", ordinal = 2)
    private boolean home;          // 与JSON的"isHome"一致
    @JSONField(
            name = "rowNum",
            ordinal = 1,
            serializeFeatures = JSONWriter.Feature.WriteNullListAsEmpty // 空列表输出为 []
    )
    private List<Integer> rowNum;    // 与JSON的"rowNum"一致（数组→List<Integer>）
    @JSONField(name = "points", ordinal = 3)
    private List<Point> points;      // 与JSON的"points"一致（数组→List<Point>）

    public Portrait() {} // 无参构造

    public boolean getHome() {
        return home;
    }

    public void setHome(boolean home) {
        this.home = home;
    }

}
