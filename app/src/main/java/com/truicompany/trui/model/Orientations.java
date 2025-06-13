package com.truicompany.trui.model;

import com.alibaba.fastjson2.annotation.JSONField;

import java.io.Serializable;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class Orientations implements Serializable {
    // Getter/Setter
    @JSONField(name = "portrait", ordinal = 1)
    private Portrait portrait;   // 与JSON的"portrait"一致
    @JSONField(name = "landscape", ordinal = 2)
    private Portrait landscape; // 与JSON的"landscape"一致

    public Orientations() {} // 无参构造

}
