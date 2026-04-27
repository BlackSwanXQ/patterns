package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import org.springframework.stereotype.Component;

@Component
public class BaseSignals {

    public SignalFunction harmonic() {
        return new SignalFunction() {
            @Override
            public double evaluate(double t) {
//                return Math.sin(2 * Math.PI * t)
//                        + 0.5 * Math.sin(6 * Math.PI * t)
//                        + 0.3 * Math.sin(10 * Math.PI * t);

                return Math.sin(2 *Math.PI * t);
            }
            @Override
            public String getName() { return "harmonic"; }
        };
    }

    public SignalFunction square() {
        return new SignalFunction() {
            @Override
            public double evaluate(double t) {
//                return Math.signum(Math.sin(2 * Math.PI * t));
                return t*t;
            }
            @Override
            public String getName() { return "square"; }
        };
    }

    public SignalFunction sawtooth() {
        return new SignalFunction() {
            @Override
            public double evaluate(double t) {
                return 2 * (t - Math.floor(t + 0.5));
            }
            @Override
            public String getName() { return "sawtooth"; }
        };
    }

    public SignalFunction chirp() {
        return new SignalFunction() {
            @Override
            public double evaluate(double t) {
                return Math.sin(2 * Math.PI * t * (1 + Math.abs(t)));
            }
            @Override
            public String getName() { return "chirp"; }
        };
    }

    public SignalFunction getByName(String name) {
        return switch (name.toLowerCase()) {
            case "harmonic" -> harmonic();
            case "square" -> square();
            case "sawtooth" -> sawtooth();
            case "chirp" -> chirp();
            default -> throw new IllegalArgumentException("Unknown signal: " + name);
        };
    }
}