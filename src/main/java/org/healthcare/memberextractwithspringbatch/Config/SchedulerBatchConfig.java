package org.healthcare.memberextractwithspringbatch.Config;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
//
//@Slf4j
//@Component
//@EnableScheduling                       // switches on @Scheduled; without it nothing runs
//@RequiredArgsConstructor
//public class SchedulerBatchConfig {
//
//    private final JobOperator jobOperator;
//    private final Job femaleMemberExtractJob;
//
//    @Scheduled(cron = "${extract.cron}", zone = "${extract.zone}")
//    public void executeJob() {
//        try {
//            log.info("Scheduler fired: starting femaleMemberExtractJob");
//            JobExecution execution = jobOperator.start(
//                    femaleMemberExtractJob,
//                    new JobParametersBuilder().toJobParameters());   // RunIdIncrementer adds run.id
//            log.info("Job finished: status={}", execution.getStatus());
//        } catch (Exception e) {
//            log.error("Scheduled job failed", e);
//        }
//    }
//}

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class SchedulerBatchConfig {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final JobOperator jobOperator;
    private final Job femaleMemberExtractJob;

    @Value("${extract.output-file}")      // not final, so Lombok keeps it out of the constructor
    private String outputFile;

    @Value("${extract.zone}")
    private String zone;

    @Scheduled(cron = "${extract.cron}", zone = "${extract.zone}")
    public synchronized void executeJob() {
        try {
            // timestamp of this run, taken when the scheduler fires
            String stamp = LocalDateTime.now(ZoneId.of(zone)).format(STAMP);
            log.info("Scheduler fired: starting femaleMemberExtractJob ({})", stamp);

            Path working = Paths.get(outputFile).toAbsolutePath();
            Files.createDirectories(working.getParent());      // create the folder if missing

            JobExecution execution = jobOperator.start(
                    femaleMemberExtractJob, new JobParametersBuilder().toJobParameters());
            log.info("Job finished: status={}", execution.getStatus());

            if ("COMPLETED".equals(String.valueOf(execution.getStatus())) && Files.exists(working)) {
                // female_members.txt  ->  female_members_20261208_101000.txt
                String name = working.getFileName().toString();
                int dot = name.lastIndexOf('.');
                String base = dot > 0 ? name.substring(0, dot) : name;
                String ext = dot > 0 ? name.substring(dot) : "";

                Path target = working.resolveSibling(base + "_" + stamp + ext);
                Files.move(working, target, StandardCopyOption.REPLACE_EXISTING);
                log.info("Extract file created: {}", target);
            } else {
                log.warn("No extract file created for run {}", stamp);
            }
        } catch (Exception e) {
            log.error("Scheduled job failed", e);
        }
    }
}