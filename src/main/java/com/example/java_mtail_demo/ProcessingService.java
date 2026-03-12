package com.example.java_mtail_demo;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class ProcessingService {

    public String processRequest(String name) {
        String contextId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("contextId", contextId);
        MDC.put("name", name);
        try {
            long totalStart = System.currentTimeMillis();

            executeStep(1, 500);
            executeStep(2, 300);
            executeStep(3, 200);

            long totalDuration = System.currentTimeMillis() - totalStart;
            log.info("Total request duration: {}ms", totalDuration);

            return "Processed in " + totalDuration + "ms";
        } finally {
            MDC.clear();
        }
    }

    private void executeStep(int step, long sleepMs) {
        log.info("Step {} started", step);
        try {
            log.info("Step {} validating input data", step);
            Thread.sleep(sleepMs / 3);
            log.info("Step {} performing computation", step);
            Thread.sleep(sleepMs / 3);
            log.info("Step {} writing results", step);
            Thread.sleep(sleepMs / 3);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Step {} ended", step);
    }
}
