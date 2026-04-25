package com.example.structural.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlotData {
    private String name;
    private String type;        // "base", "step", "result"
    private double[] x;
    private double[] y;
    private String lineStyle;   // "dot", "solid", "bold"
    private String color;
    private double opacity;
}