package com.example.structural.service;

import com.example.structural.model.SignalFunction;

/**
 * Декоратор для вычисления производной функции
 */
public class DerivativeDecorator extends SignalDecorator {
    private static final double H = 1e-6; // чуть увеличил шаг

    public DerivativeDecorator(SignalFunction signal) {
        super(signal,
                "d/dx[" + signal.getName() + "]",
                "📐",
                "derivative");
    }

    @Override
    public double evaluate(double t) {
        double f1 = decoratedSignal.evaluate(t + H);
        double f2 = decoratedSignal.evaluate(t - H);
        double derivative = (f1 - f2) / (2 * H);

        // Проверка на адекватность
        if (Double.isNaN(derivative) || Double.isInfinite(derivative)) {
            return 0;
        }

        return derivative;
    }
}