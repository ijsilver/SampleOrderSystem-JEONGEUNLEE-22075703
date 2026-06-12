package org.example.controller;

import org.example.model.Sample;
import org.example.repository.Repository;
import org.example.view.SampleView;

import java.util.List;

public class SampleController {

    private final Repository<Sample, Long> repository;
    private final SampleView view;

    public SampleController(Repository<Sample, Long> repository, SampleView view) {
        this.repository = repository;
        this.view = view;
    }

    public void addSample(String name, double yield, int stock, int productionTime) {
        if (name == null || name.isBlank()) {
            view.showError("시료 이름은 비울 수 없습니다.");
            return;
        }
        if (yield < 0.0 || yield > 1.0) {
            view.showError("수율은 0.0 이상 1.0 이하여야 합니다.");
            return;
        }
        Sample sample = new Sample(name.trim(), yield);
        sample.setStock(stock);
        sample.setProductionTime(productionTime);
        repository.save(sample);
        view.showMessage("시료 등록 완료: " + name.trim());
    }

    public void listSamples() {
        view.showAllSamples(repository.findAll());
    }

    public void searchByName(String keyword) {
        List<Sample> result = repository.findAll().stream()
                .filter(s -> keyword == null || keyword.isBlank() || s.getName().contains(keyword))
                .toList();
        view.showAllSamples(result);
    }
}
