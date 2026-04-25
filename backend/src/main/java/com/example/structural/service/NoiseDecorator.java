package com.example.structural.service;

import com.example.structural.model.SignalFunction;

public class NoiseDecorator extends SignalDecorator {
    private final double amplitude;

    public NoiseDecorator(SignalFunction signal, double amplitude) {
        super(signal, "Шум ±" + amplitude, "∼", "noise");
        this.amplitude = amplitude;
    }

    @Override
    public double evaluate(double t) {
        double pseudoRandom = Math.sin(t * 127.1) * 43758.5453 % 1;
        return decoratedSignal.evaluate(t) + (pseudoRandom - 0.5) * 2 * amplitude;
    }
}