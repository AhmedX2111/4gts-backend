package com.nis._gtsbackend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables Spring's scheduled task execution for background jobs.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
