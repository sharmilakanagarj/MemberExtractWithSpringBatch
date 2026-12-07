package org.healthcare.memberextractwithspringbatch.Config;

import org.healthcare.memberextractwithspringbatch.Enitity.Member;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;


@Component
public class MemberProcessor implements ItemProcessor<Member, Member> {

    @Override
    public Member process(Member member) {
        // keep only female members; returning null drops the record
        if (member.GENDER() != null && member.GENDER().trim().equalsIgnoreCase("F")) {
            return member;
        }
        return null;
    }
}