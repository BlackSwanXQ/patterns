package com.example.structural.service;

import com.example.structural.model.SignalFunction;

public class IntegralDecorator extends SignalDecorator {
    private static final double H = 1e-2;

    public IntegralDecorator(SignalFunction signal) {
        super(signal,
                "∫[" + signal.getName() + "]dt",
                "∫",
                "integral");
    }

    @Override
    public double evaluate(double t) {
        double integral = 0;
        double a = Math.min(0, t);
        double b = Math.max(0, t);

        int steps = (int) ((b - a) / H);
        if (steps < 1) steps = 1;

        double step = (b - a) / steps;

        for (int i = 0; i < steps; i++) {
            double x1 = a + i * step;
            double x2 = x1 + step;
            double f1 = decoratedSignal.evaluate(x1);
            double f2 = decoratedSignal.evaluate(x2);

            // Проверка на адекватность значений
            if (!Double.isNaN(f1) && !Double.isInfinite(f1) &&
                    !Double.isNaN(f2) && !Double.isInfinite(f2)) {
                integral += (f1 + f2) * step / 2;
            }
        }

        return (t >= 0) ? integral : -integral;
    }
}