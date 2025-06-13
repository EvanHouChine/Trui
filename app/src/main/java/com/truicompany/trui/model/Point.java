package com.truicompany.trui.model;

import com.alibaba.fastjson2.annotation.JSONField;

import java.io.Serializable;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class Point implements Serializable {
    // Getter/Setter
    // 假设 JSON 中键为 "x"（数值类型）
    @JSONField(name = "x",  ordinal = 1)
    private int x;

    // 假设 JSON 中键为 "y"（数值类型）
    @JSONField(name = "y",  ordinal = 2)
    private int y;

    // 假设 JSON 中键为 "img"（图片路径）
    @JSONField(name = "img",  ordinal = 3)
    private String img;

    // 假设 JSON 中键为 "clickUrl"（点击跳转路径）
    @JSONField(name = "clickUrl",  ordinal = 4)
    private String clickUrl;

    public Point() {} // 无参构造

}
