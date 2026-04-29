package com.example.structural.controller;

import com.example.structural.dto.PlotData;
import com.example.structural.dto.SignalRequest;
import com.example.structural.dto.SignalResponse;
import com.example.structural.model.SignalFunction;
import com.example.structural.service.SignalFactory;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/signals")
@CrossOrigin(origins = "*")
public class SignalController {

    private final SignalFactory signalFactory;

    public SignalController(SignalFactory signalFactory) {
        this.signalFactory = signalFactory;
    }

    @PostMapping("/build")
    public SignalResponse buildSignal(@RequestBody SignalRequest request) {
        // Создаём базовый сигнал
        SignalFunction signal = signalFactory.createSignal(request.getSignalType());

        double tMin = request.getTMin();
        double tMax = request.getTMax();
        int points = request.getPoints();

        // Генерируем точки t
        double[] t = new double[points];
        if (points == 1) {
            t[0] = tMin;
        } else {
            double step = (tMax - tMin) / (points - 1);
            for (int i = 0; i < points; i++) {
                t[i] = tMin + i * step;
            }
        }

        List<PlotData> plots = new ArrayList<>();

        // Базовый сигнал
        double[] baseY = new double[points];
        for (int i = 0; i < points; i++) baseY[i] = signal.evaluate(t[i]);
        plots.add(new PlotData(
                "Исходный: " + request.getSignalType(),
                "base", t, baseY, "dot", "#888", 1.0
        ));

        // Промежуточные шаги (если запрошены)
        if (request.isShowSteps() && request.getDecorators() != null
                && request.getDecorators().size() > 1) {

            SignalFunction stepSignal = signal;
            String[] colors = {"#3498db", "#2ecc71", "#f39c12", "#9b59b6",
                    "#e67e22", "#1abc9c", "#e91e63", "#00bcd4"};

            for (int d = 0; d < request.getDecorators().size() - 1; d++) {
                stepSignal = signalFactory.applyDecorators(
                        stepSignal,
                        List.of(request.getDecorators().get(d))
                );

                double[] stepY = new double[points];
                for (int i = 0; i < points; i++) stepY[i] = stepSignal.evaluate(t[i]);

                plots.add(new PlotData(
                        "Шаг " + (d + 1),
                        "step", t, stepY, "solid",
                        colors[d % colors.length], 0.7
                ));
            }
        }

        // Финальный результат
        if (request.getDecorators() != null && !request.getDecorators().isEmpty()) {
            SignalFunction result = signalFactory.applyDecorators(
                    signal, request.getDecorators()
            );

            double[] resultY = new double[points];
            for (int i = 0; i < points; i++) resultY[i] = result.evaluate(t[i]);

            plots.add(new PlotData(
                    "Результат", "result", t, resultY, "bold", "#e74c3c", 1.0
            ));

            // Вычисляем макс амплитуду
            double maxAmp = 0;
            for (double y : resultY) {
                if (Math.abs(y) > maxAmp) maxAmp = Math.abs(y);
            }

            SignalResponse response = new SignalResponse();
            response.setSignalName(request.getSignalType());
            response.setSignalFormula(getFormula(request.getSignalType()));
            response.setDecoratorChain(signalFactory.extractDecoratorChain(result));
            response.setPlots(plots);
            response.setMaxAmplitude(maxAmp);
            response.setDecoratorCount(request.getDecorators().size());

            return response;
        }

        // Без декораторов
        SignalResponse response = new SignalResponse();
        response.setSignalName(request.getSignalType());
        response.setSignalFormula(getFormula(request.getSignalType()));
        response.setDecoratorChain(List.of());
        response.setPlots(plots);
        response.setMaxAmplitude(
                Arrays.stream(baseY).map(Math::abs).max().orElse(0)
        );
        response.setDecoratorCount(0);

        return response;
    }

    private String getFormula(String type) {
        return switch (type) {
            case "harmonic" -> "s(t) = sin(2πt) + 0.5·sin(6πt) + 0.3·sin(10πt)";
            case "square" -> "s(t) = sign(sin(2πt))";
            case "sawtooth" -> "s(t) = 2·(t - floor(t + 0.5))";
            case "chirp" -> "s(t) = sin(2π·t·(1 + |t|))";
            default -> "s(t)";
        };
    }
}