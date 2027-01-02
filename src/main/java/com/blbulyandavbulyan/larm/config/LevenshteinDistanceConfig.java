package com.blbulyandavbulyan.larm.config;

import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LevenshteinDistanceConfig {
    @Bean
    public LevenshteinDistance levenshteinDistance() {
        return LevenshteinDistance.getDefaultInstance();
    }
}
