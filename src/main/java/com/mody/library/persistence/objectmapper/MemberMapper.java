package com.mody.library.persistence.objectmapper;

import com.mody.library.enums.MemberType;
import com.mody.library.model.Member;
import com.mody.library.persistence.entity.MemberEntity;
import org.springframework.stereotype.Component;

@Component
public class MemberMapper
{
    public MemberEntity toEntity(Member member)
    {
        return new MemberEntity(member.getId(), member.getName(), member.getEmail(), member.getType());
    }

    public Member toDomain(MemberEntity memberEntity)
    {
        return Member.reconstitute(
                memberEntity.getId(),
                memberEntity.getName(),
                memberEntity.getEmail(),
                memberEntity.getType()
        );
    }
}
