package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import lombok.Getter;

@Getter
public abstract class SignalDecorator implements SignalFunction {
    protected final SignalFunction decoratedSignal;
    private final String label;
    private final String icon;
    private final String type;

    protected SignalDecorator(SignalFunction decoratedSignal, String label, String icon, String type) {
        this.decoratedSignal = decoratedSignal;
        this.label = label;
        this.icon = icon;
        this.type = type;
    }

    @Override
    public String getName() {
        return decoratedSignal.getName();
    }

    public SignalFunction getInnerSignal() {
        return decoratedSignal;
    }
}