package com.example.structural.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SignalResponse {
    private String signalName;
    private String signalFormula;
    private List<Map<String, Object>> decoratorChain;
    private List<PlotData> plots;
    private double maxAmplitude;
    private int decoratorCount;
}