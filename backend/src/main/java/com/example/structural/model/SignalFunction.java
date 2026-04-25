package com.example.structural.model;

@FunctionalInterface
public interface SignalFunction {
    double evaluate(double t);

    default String getName() {
        return "signal";
    }
}