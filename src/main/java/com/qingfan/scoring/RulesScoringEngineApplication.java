package com.qingfan.scoring;

import com.qingfan.scoring.common.AppKeysProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties(AppKeysProperties.class)
@SpringBootApplication
public class RulesScoringEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(RulesScoringEngineApplication.class, args);
    }

}
