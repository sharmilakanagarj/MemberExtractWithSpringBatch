
package org.healthcare.memberextractwithspringbatch.Config;

import org.healthcare.memberextractwithspringbatch.Enitity.Member;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import javax.sql.DataSource;
import java.nio.file.Paths;
import java.time.LocalDate;

@Configuration
public class MemberReader {

//    @Value("${batch.file.path}")
//    private String batchFilePath;
//
//    @Bean
//    public FlatFileItemReader<Member> memberFileReader() {
//        return new FlatFileItemReaderBuilder<Member>()
//                .name("memberFileReader")
//                .resource(new FileSystemResource(
//                        Paths.get(batchFilePath, "MemberExtract.csv")))
//                .linesToSkip(1)
//                .delimited()
//                .delimiter("|")
//                .names("MEMBER_ID", "FIRST_NAME", "LAST_NAME",
//                        "DOB", "GENDER", "POLICY_ID")
//                .fieldSetMapper(fs -> new Member(
//                        fs.readLong("MEMBER_ID"),
//                        fs.readString("FIRST_NAME"),
//                        fs.readString("LAST_NAME"),
//                        LocalDate.parse(fs.readString("DOB")),
//                        fs.readString("GENDER"),
//                        fs.readString("POLICY_ID")))
//                .build();
//    }

    @Bean
    public JdbcCursorItemReader<Member> memberFileReader(
            DataSource dataSource) {

        return new JdbcCursorItemReaderBuilder<Member>()
                .name("memberReader")
                .dataSource(dataSource)
                .sql("""
                        SELECT
                            MEMBER_ID,
                            FIRST_NAME,
                            LAST_NAME,
                            DOB,
                            GENDER,
                            POLICY_ID
                        FROM MEMBER
                        """)
                .rowMapper((rs, rowNum) ->
                        new Member(
                                rs.getLong("MEMBER_ID"),
                                rs.getString("FIRST_NAME"),
                                rs.getString("LAST_NAME"),
                                rs.getDate("DOB").toLocalDate(),
                                rs.getString("GENDER"),
                                rs.getString("POLICY_ID")
                        ))
                .build();
    }

}

