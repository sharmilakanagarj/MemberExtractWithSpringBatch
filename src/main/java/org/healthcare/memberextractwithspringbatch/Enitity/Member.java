package org.healthcare.memberextractwithspringbatch.Enitity;

import java.time.LocalDate;


public record Member(Long MEMBER_ID,String FIRST_NAME, String LAST_NAME, LocalDate DOB, String GENDER,String POLICY_ID) {
}
