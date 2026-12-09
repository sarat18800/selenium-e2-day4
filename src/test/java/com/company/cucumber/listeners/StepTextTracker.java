package com.company.cucumber.listeners;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.PickleStepTestStep;
import io.cucumber.plugin.event.TestStepStarted;

/**
 * Remembers the text of the last Gherkin step that started, per thread.
 * Hook events are ignored, so the value always describes a real step such as
 * "Then the products page should be displayed". Used to caption screenshots.
 */
public final class StepTextTracker implements ConcurrentEventListener {
    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    public static String currentStepText() {
        String text = CURRENT.get();
        return text == null ? "step" : text;
    }

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestStepStarted.class, event -> {
            if (event.getTestStep() instanceof PickleStepTestStep step) {
                CURRENT.set(step.getStep().getText());
            }
        });
    }
}
