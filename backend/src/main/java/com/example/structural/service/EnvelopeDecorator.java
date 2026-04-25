package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import com.example.structural.service.SignalDecorator;

public class EnvelopeDecorator extends SignalDecorator {
    private final double decay;

    public EnvelopeDecorator(SignalFunction signal, double decay) {
        super(signal, "Затухание e^(-" + decay + "|t|)", "📉", "envelope");
        this.decay = decay;
    }

    @Override
    public double evaluate(double t) {
        return decoratedSignal.evaluate(t) * Math.exp(-decay * Math.abs(t));
    }
}