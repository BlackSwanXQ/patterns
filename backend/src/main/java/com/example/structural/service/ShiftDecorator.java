package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import com.example.structural.service.SignalDecorator;

public class ShiftDecorator extends SignalDecorator {
    private final double shift;

    public ShiftDecorator(SignalFunction signal, double shift) {
        super(signal, "Сдвиг " + (shift >= 0 ? "+" : "") + shift, "↕️", "shift");
        this.shift = shift;
    }

    @Override
    public double evaluate(double t) {
        return decoratedSignal.evaluate(t) + shift;
    }
}