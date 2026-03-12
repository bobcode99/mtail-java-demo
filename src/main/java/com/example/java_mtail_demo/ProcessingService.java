package com.example.java_mtail_demo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProcessingService {

    public String processRequest() {
        long totalStart = System.currentTimeMillis();

        executeStep(1, 500);
        executeStep(2, 300);
        executeStep(3, 200);

        long totalDuration = System.currentTimeMillis() - totalStart;
        log.info("Total request duration: {}ms", totalDuration);

        return "Processed in " + totalDuration + "ms";
    }

    private void executeStep(int step, long sleepMs) {
        log.info("Step {} started", step);
        long start = System.currentTimeMillis();
        try {
            Thread.sleep(sleepMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        long duration = System.currentTimeMillis() - start;
        log.info("Step {} ended duration {}ms", step, duration);
    }
}
