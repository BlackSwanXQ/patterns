package com.example.structural.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SignalRequest {
    private String signalType;
    private double tMin;
    private double tMax;
    private int points;
    private List<Map<String, Object>> decorators;
    private boolean showSteps;
}