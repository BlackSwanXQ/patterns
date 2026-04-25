package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import com.example.structural.service.SignalDecorator;

public class QuantizeDecorator extends SignalDecorator {
    private final int levels;
    private final double step;
    private final double offset;

    public QuantizeDecorator(SignalFunction signal, int levels) {
        super(signal, "Квантование (" + levels + " уровней)", "🔢", "quantize");
        this.levels = levels;
        this.step = 4.0 / (levels - 1);
        this.offset = 2.0;
    }

    @Override
    public double evaluate(double t) {
        double value = decoratedSignal.evaluate(t);
        return Math.round((value + offset) / step) * step - offset;
    }
}