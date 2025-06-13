package com.truicompany.trui.model;

import com.alibaba.fastjson2.annotation.JSONField;

import java.io.Serializable;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class CommonResolution implements Serializable {
    // Getter/Setter
    @JSONField(name = "juliUrl", ordinal = 1)
    private String juliUrl;          // 与JSON的"juliUrl"一致
    @JSONField(name = "orientations", ordinal = 2)
    private Orientations orientations; // 与JSON的"orientations"一致

    public CommonResolution() {} // 无参构造

}
