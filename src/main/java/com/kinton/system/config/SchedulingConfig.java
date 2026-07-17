package com.kinton.system.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启用 Spring @Scheduled 定时任务
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
