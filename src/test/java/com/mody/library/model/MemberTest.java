package com.mody.library.model;

import com.mody.library.enums.MemberType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class MemberTest
{
    @Test
    void shouldCreateMember()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Smith",
                    "john@example.com",
                MemberType.STANDARD
        );

        assertNotNull(member.getId());
        assertEquals("John Smith", member.getName());
        assertEquals("john@example.com", member.getEmail());
        assertEquals(MemberType.STANDARD, member.getType());
    }

    @Test
    void shouldGenerateDifferentIdsForDifferentMembers()
    {
        Member member1 = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Member member2 = Member.reconstitute(
                UUID.randomUUID(),
                "jane smith",
                "jane@example.com",
                MemberType.STANDARD
        );

        assertNotEquals(member1.getId(), member2.getId());
    }

}
