package com.example.structural.service;

import com.example.structural.model.SignalFunction;

public class ClipDecorator extends SignalDecorator {
    private final double min;
    private final double max;

    public ClipDecorator(SignalFunction signal, double min, double max) {
        super(signal, "Ограничение ±" + max, "✂️", "clip");
        this.min = min;
        this.max = max;
    }

    @Override
    public double evaluate(double t) {
        double value = decoratedSignal.evaluate(t);
        return Math.max(min, Math.min(max, value));
    }
}