package com.example.java_mtail_demo;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
public class ProcessingService {

    public String processRequest(String name) {
        String contextId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("contextId", contextId);
        try {
            long totalStart = System.currentTimeMillis();

            log.info("==== api start ====");
            log.info("the person: {}", name);

            executeStep(1, 500);
            executeStep(2, 300);
            executeStep(3, 200);

            long totalDuration = System.currentTimeMillis() - totalStart;
            long totalSeconds = totalDuration / 1000;
            log.info("the api has been finish. duration: {} seconds.", totalSeconds);
            log.info("==== api end ====");

            return "Processed in " + totalDuration + "ms";
        } catch (StepFailedException e) {
            log.error("api failed at step {}: {}", e.getStep(), e.getMessage());
            log.info("==== api end ====");
            return "Failed at step " + e.getStep();
        } finally {
            MDC.clear();
        }
    }

    private void executeStep(int step, long sleepMs) {
        log.info("step {} start", step);
        try {
            log.info("process something do 1");
            Thread.sleep(sleepMs / 3);
            log.info("process something do 2");
            Thread.sleep(sleepMs / 3);

            // randomly fail ~15% of the time
            if (ThreadLocalRandom.current().nextInt(100) < 15) {
                throw new StepFailedException(step, "unexpected error in processing");
            }

            log.info("process something do 3");
            Thread.sleep(sleepMs / 3);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new StepFailedException(step, "interrupted");
        }
        log.info("step {} end", step);
    }

    private static class StepFailedException extends RuntimeException {
        private final int step;

        StepFailedException(int step, String message) {
            super(message);
            this.step = step;
        }

        int getStep() {
            return step;
        }
    }
}
