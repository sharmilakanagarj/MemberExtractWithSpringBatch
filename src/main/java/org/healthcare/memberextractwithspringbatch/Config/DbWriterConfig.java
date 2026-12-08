package org.healthcare.memberextractwithspringbatch.Config;

import org.healthcare.memberextractwithspringbatch.Enitity.Member;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.sql.DataSource;

import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.jdbc.core.DataClassRowMapper;




@Configuration
public class DbWriterConfig {

    @Bean
    public JdbcCursorItemReader<Member> memberCursorReader(DataSource dataSource,
                                                           @Value("${extract.chunk-size}") int fetchSize) {
        return new JdbcCursorItemReaderBuilder<Member>()
                .name("memberCursorReader")
                .dataSource(dataSource)
                .sql("SELECT MEMBER_ID, FIRST_NAME, LAST_NAME, DOB, GENDER, POLICY_ID "
                        + "FROM MEMBER ORDER BY MEMBER_ID")
                .rowMapper(new DataClassRowMapper<>(Member.class))
                .fetchSize(fetchSize)
                .build();
    }
}