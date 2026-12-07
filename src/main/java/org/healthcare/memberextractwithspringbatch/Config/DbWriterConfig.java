package org.healthcare.memberextractwithspringbatch.Config;

import org.healthcare.memberextractwithspringbatch.Enitity.Member;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.sql.DataSource;
import org.healthcare.memberextractwithspringbatch.Enitity.Member;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.DataClassRowMapper;

import javax.sql.DataSource;
//
//@Configuration
//public class DbWriterConfig {
//
//    @Bean
//    public JdbcBatchItemWriter<Member> memberDbWriter(
//            DataSource dataSource) {
//
//        return new JdbcBatchItemWriterBuilder<Member>()
//                .dataSource(dataSource)
//                .sql("""
//                    INSERT INTO FEMALE_MEMBER
//                    (
//                      MEMBER_ID,
//                      FIRST_NAME,
//                      LAST_NAME,
//                      DOB,
//                      GENDER,
//                      POLICY_ID
//                    )
//                    VALUES
//                    (
//                      :MEMBER_ID,
//                      :FIRST_NAME,
//                      :LAST_NAME,
//                      :DOB,
//                      :GENDER,
//                      :POLICY_ID
//                    )
//                    """)
//                .beanMapped()
//                .build();
//    }
//}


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