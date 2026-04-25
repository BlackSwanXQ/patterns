package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import com.example.structural.service.SignalDecorator;

public class RectifyDecorator extends SignalDecorator {

    public RectifyDecorator(SignalFunction signal) {
        super(signal, "Выпрямление |s(t)|", "⑊", "rectify");
    }

    @Override
    public double evaluate(double t) {
        return Math.abs(decoratedSignal.evaluate(t));
    }
}