package com.mu.config;

import com.mu.service.BackupService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.util.TimeZone;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class BackupScheduler {

    private static final String CRON_KEY = "backup:cron";
    private static final String DEFAULT_CRON = "0 0 0 * * ?";

    private final TaskScheduler taskScheduler;
    private final StringRedisTemplate redisTemplate;
    private final BackupService backupService;

    private ScheduledFuture<?> future;

    @PostConstruct
    public void init() {
        schedule();
    }

    public void schedule() {
        if (future != null && !future.isCancelled()) {
            future.cancel(false);
        }
        String cron = getCron();
        future = taskScheduler.schedule(backupService::backup, new CronTrigger(cron, TimeZone.getDefault()));
        log.info("备份定时任务已调度, cron: {}", cron);
    }

    public String getCron() {
        String cron = redisTemplate.opsForValue().get(CRON_KEY);
        return cron != null ? cron : DEFAULT_CRON;
    }

    public void updateCron(String cron) {
        redisTemplate.opsForValue().set(CRON_KEY, cron);
        schedule();
    }
}
