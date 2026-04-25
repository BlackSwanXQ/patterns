package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import com.example.structural.service.SignalDecorator;

public class AmplifyDecorator extends SignalDecorator {
    private final double factor;

    public AmplifyDecorator(SignalFunction signal, double factor) {
        super(signal, factor >= 1 ? "Усиление ×" + factor : "Ослабление ×" + factor,
                factor >= 1 ? "📢" : "🔉",
                factor >= 1 ? "amplify" : "attenuate");
        this.factor = factor;
    }

    @Override
    public double evaluate(double t) {
        return decoratedSignal.evaluate(t) * factor;
    }
}