package org.healthcare.memberextractwithspringbatch.Config;
import org.healthcare.memberextractwithspringbatch.Enitity.Member;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import java.time.format.DateTimeFormatter;

@Configuration
public class MemberWriter {

    @Value("${extract.output-file}")
    private String outputFile;

    @Bean
    public FlatFileItemWriter<Member> memberFileWriter() {
        return new FlatFileItemWriterBuilder<Member>()
                .name("memberFileWriter")
                .resource(new FileSystemResource(outputFile))
                .headerCallback(w -> w.write("MEMBER_ID|FIRST_NAME|LAST_NAME|GENDER|POLICY_ID|DOB"))
                .lineAggregator(m -> String.join("|",
                        String.valueOf(m.MEMBER_ID()),
                        m.FIRST_NAME(),
                        m.LAST_NAME(),
                        m.GENDER(),
                        m.POLICY_ID(),
                        m.DOB() == null ? "" : m.DOB().format(DateTimeFormatter.BASIC_ISO_DATE)))
                .build();
    }
}