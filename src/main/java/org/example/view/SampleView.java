package org.example.view;

import org.example.model.Sample;

import java.util.List;

public class SampleView {

    public void showSample(Sample sample) {
        System.out.printf("  [%d] %s (수율: %.0f%%, 재고: %d개, 생산시간: %d분)%n",
                sample.getId(), sample.getName(), sample.getYield() * 100,
                sample.getStock(), sample.getProductionTime());
    }

    public void showAllSamples(List<Sample> samples) {
        if (samples.isEmpty()) {
            showMessage("등록된 시료 없음");
            return;
        }
        samples.forEach(this::showSample);
    }

    public void showMessage(String message) {
        System.out.println("  >> " + message);
    }

    public void showError(String error) {
        System.out.println("  [ERROR] " + error);
    }
}
