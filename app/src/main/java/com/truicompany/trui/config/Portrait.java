package com.truicompany.trui.config;

import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

// 竖屏实体类
@Data
public class Portrait {
    // Getters 和 Setters
    private List<Point> points;
    private boolean isMain;
    private List<Integer> rowNum;

}
