package org.example.fake;

import org.example.model.Sample;
import org.example.view.SampleView;

import java.util.ArrayList;
import java.util.List;

public class FakeSampleView extends SampleView {

    public final List<String> messages = new ArrayList<>();
    public final List<String> errors = new ArrayList<>();

    @Override
    public void showMessage(String message) {
        messages.add(message);
    }

    @Override
    public void showError(String error) {
        errors.add(error);
    }

    @Override
    public void showSample(Sample sample) {
        messages.add(sample.toString());
    }

    @Override
    public void showAllSamples(List<Sample> samples) {
        if (samples.isEmpty()) {
            showMessage("등록된 시료 없음");
            return;
        }
        samples.forEach(this::showSample);
    }

    public boolean hasError() {
        return !errors.isEmpty();
    }

    public boolean hasMessage() {
        return !messages.isEmpty();
    }
}
