package org.healthcare.memberextractwithspringbatch.Config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling                       // switches on @Scheduled; without it nothing runs
@RequiredArgsConstructor
public class SchedulerBatchConfig {

    private final JobOperator jobOperator;
    private final Job femaleMemberExtractJob;

    @Scheduled(cron = "${extract.cron}", zone = "${extract.zone}")
    public void executeJob() {
        try {
            log.info("Scheduler fired: starting femaleMemberExtractJob");
            JobExecution execution = jobOperator.start(
                    femaleMemberExtractJob,
                    new JobParametersBuilder().toJobParameters());   // RunIdIncrementer adds run.id
            log.info("Job finished: status={}", execution.getStatus());
        } catch (Exception e) {
            log.error("Scheduled job failed", e);
        }
    }
}