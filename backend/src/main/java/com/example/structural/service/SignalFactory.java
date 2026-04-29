package com.example.structural.service;

import com.example.structural.model.SignalFunction;
import com.example.structural.service.BaseSignals;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SignalFactory {

    private final BaseSignals baseSignals;

    public SignalFactory(BaseSignals baseSignals) {
        this.baseSignals = baseSignals;
    }

    public SignalFunction createSignal(String type) {
        return baseSignals.getByName(type);
    }

    public SignalFunction applyDecorators(SignalFunction signal,
                                          List<Map<String, Object>> decorators) {
        SignalFunction result = signal;
        for (Map<String, Object> decoratorConfig : decorators) {
            result = applyDecorator(result, decoratorConfig);
        }
        return result;
    }

    private SignalFunction applyDecorator(SignalFunction signal,
                                          Map<String, Object> config) {
        String type = (String) config.get("type");

        return switch (type) {
            case "lowpass" -> new LowPassDecorator(signal,
                    getIntParam(config, "windowSize", 5));
            case "amplify" -> new AmplifyDecorator(signal,
                    getDoubleParam(config, "factor", 2.0));
            case "attenuate" -> new AmplifyDecorator(signal,
                    getDoubleParam(config, "factor", 0.3));
            case "envelope" -> new EnvelopeDecorator(signal,
                    getDoubleParam(config, "decay", 0.2));
            case "quantize" -> new QuantizeDecorator(signal,
                    getIntParam(config, "levels", 5));
            case "clip" -> new ClipDecorator(signal, -1.5, 1.5);
            case "rectify" -> new RectifyDecorator(signal);
            case "shift" -> new ShiftDecorator(signal,
                    getDoubleParam(config, "value", 1.0));
            case "noise" -> new NoiseDecorator(signal,
                    getDoubleParam(config, "amplitude", 0.3));
            case "derivative" -> new DerivativeDecorator(signal);
            case "integral" -> new IntegralDecorator(signal);
            default -> throw new IllegalArgumentException("Unknown decorator: " + type);
        };
    }

    private int getIntParam(Map<String, Object> config, String key, int defaultValue) {
        Object value = config.get(key);
        return value instanceof Number n ? n.intValue() : defaultValue;
    }

    private double getDoubleParam(Map<String, Object> config, String key, double defaultValue) {
        Object value = config.get(key);
        return value instanceof Number n ? n.doubleValue() : defaultValue;
    }

    public List<Map<String, Object>> extractDecoratorChain(SignalFunction signal) {
        List<Map<String, Object>> chain = new ArrayList<>();

        SignalFunction current = signal;
        while (current instanceof SignalDecorator decorator) {
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("type", decorator.getType());
            info.put("label", decorator.getLabel());
            info.put("icon", decorator.getIcon());
            chain.add(info);
            current = decorator.getInnerSignal();
        }

        Collections.reverse(chain); // От базового к верхнему
        return chain;
    }
}