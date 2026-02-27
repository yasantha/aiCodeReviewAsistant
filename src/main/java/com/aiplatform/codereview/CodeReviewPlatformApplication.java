package com.aiplatform.codereview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class CodeReviewPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeReviewPlatformApplication.class, args);
    }
}
