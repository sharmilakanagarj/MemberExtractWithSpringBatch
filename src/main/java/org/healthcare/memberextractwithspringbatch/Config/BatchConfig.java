
package org.healthcare.memberextractwithspringbatch.Config;

import org.healthcare.memberextractwithspringbatch.Enitity.Member;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    // STEP 1: Read, process and write member records
    @Bean
    public Step femaleExtractStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JdbcCursorItemReader<Member> memberCursorReader,
            MemberProcessor memberProcessor,
            FlatFileItemWriter<Member> memberFileWriter) {

        return new StepBuilder("femaleExtractStep", jobRepository)
                .<Member, Member>chunk(1000)
                .transactionManager(transactionManager)
                .reader(memberCursorReader)
                .processor(memberProcessor)
                .writer(memberFileWriter)
                .build();
    }

    // STEP 2: Create the Spring Batch job
    @Bean
    public Job femaleMemberExtractJob(
            JobRepository jobRepository,
            Step femaleExtractStep) {

        return new JobBuilder("femaleMemberExtractJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(femaleExtractStep)
                .build();
    }
}
