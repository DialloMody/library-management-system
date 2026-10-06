package com.mody.library.libraryService.persistence.mapper;

import com.mody.library.enums.MemberType;
import com.mody.library.model.Member;
import com.mody.library.persistence.entity.MemberEntity;
import com.mody.library.persistence.objectmapper.MemberMapper;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MemberMapperTest
{
    private final MemberMapper memberMapper = new MemberMapper();

    @Test
    void shouldMapMemberToMemberEntity()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD);

        MemberEntity memberEntity = memberMapper.toEntity(member);

        assertEquals(member.getId(), memberEntity.getId());
        assertEquals(member.getName(), memberEntity.getName());
        assertEquals(member.getEmail(), memberEntity.getEmail());
        assertEquals(member.getType(), memberEntity.getType());
    }

    @Test
    void shouldMapMemberEntityToMemberDto()
    {
        UUID id = UUID.randomUUID();

        MemberEntity entity = new MemberEntity(
                id,
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Member member = memberMapper.toDomain(entity);

        assertEquals(id, member.getId());
        assertEquals("john smith", member.getName());
        assertEquals("john@example.com", member.getEmail());
        assertEquals(MemberType.STANDARD, member.getType());
    }

    @Test
    void shouldRejectNullMember()
    {
        assertThrows(NullPointerException.class, () -> memberMapper.toDomain(null));

    }

    @Test
    void shouldRejectNullMemberEntity()
    {
        assertThrows(NullPointerException.class, () -> memberMapper.toEntity(null));
    }
}
