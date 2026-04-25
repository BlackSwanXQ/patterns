package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import com.example.structural.service.SignalDecorator;

public class LowPassDecorator extends SignalDecorator {
    private final double[] buffer;
    private int bufferIndex = 0;
    private int bufferCount = 0;

    public LowPassDecorator(SignalFunction signal, int windowSize) {
        super(signal, "Фильтр НЧ", "🔇", "lowpass");
        this.buffer = new double[windowSize];
    }

    public LowPassDecorator(SignalFunction signal) {
        this(signal, 5);
    }

    @Override
    public double evaluate(double t) {
        double value = decoratedSignal.evaluate(t);

        buffer[bufferIndex] = value;
        bufferIndex = (bufferIndex + 1) % buffer.length;
        if (bufferCount < buffer.length) bufferCount++;

        double sum = 0;
        for (int i = 0; i < bufferCount; i++) {
            sum += buffer[i];
        }
        return sum / bufferCount;
    }
}