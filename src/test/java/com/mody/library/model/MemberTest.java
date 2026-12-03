package com.mody.library.model;

import com.mody.library.enums.MemberType;
import jakarta.validation.constraints.Null;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class MemberTest
{
    @Test
    void shouldCreateMember()
    {
        Member member = new Member(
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
        Member member1 = new Member(
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Member member2 = new Member(
                "jane smith",
                "jane@example.com",
                MemberType.STANDARD
        );

        assertNotNull(member1.getId());
        assertNotNull(member2.getId());
        assertNotEquals(member1.getId(), member2.getId());
    }

    @Test
    void shouldRejectNullName()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Member(
                        null,
                        "john@example.com",
                        MemberType.STANDARD
                )
        );

        assertEquals("Name cannot be null.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankName()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Member(
                        " ",
                        "john@example.com",
                        MemberType.STANDARD
                )
        );

        assertEquals("Name cannot be blank.", exception.getMessage());
    }

    @Test
    void shouldRejectNullEmail()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Member(
                        "John Smith",
                        null,
                        MemberType.STANDARD
                )
        );

        assertEquals("Email cannot be null.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankEmail()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Member(
                        "John Smith",
                        "   ",
                        MemberType.STANDARD
                )
        );

        assertEquals("Email cannot be blank.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "invalid-email",
            "john@",
            "@example.com",
            "john@example",
            "john smith@example.com",
            "john@@example.com"
    })
    void shouldRejectInvalidEmailFormat(String email)
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Member(
                        "John Smith",
                        email,
                        MemberType.STANDARD
                )
        );

        assertEquals("Email format is invalid.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "john@example.com",
            "john.smith@example.com",
            "john+test@example.com",
            "john_smith@example.com",
            "john@example.co.uk",
            "john@sub.example.com"
    })
    void shouldAcceptValidEmailFormat(String email)
    {
        Member member = assertDoesNotThrow(
                () -> new Member(
                        "John Smith",
                        email,
                        MemberType.STANDARD
                )
        );

        assertEquals(email, member.getEmail());
    }

    @Test
    void shouldRejectNullMemberType()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Member(
                        "John Smith",
                        "john@example.com",
                        null
                )
        );

        assertEquals("Member type cannot be null.", exception.getMessage());
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void shouldAcceptAllMemberTypes(MemberType type)
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                type
        );

        assertEquals(type, member.getType());
    }

    @Test
    void shouldReconstituteMember()
    {
        UUID id = UUID.randomUUID();

        Member member = Member.reconstitute(
                id,
                "John Smith",
                "john@example.com",
                MemberType.PREMIUM
        );

        assertEquals(id, member.getId());
        assertEquals("John Smith", member.getName());
        assertEquals("john@example.com", member.getEmail());
        assertEquals(MemberType.PREMIUM, member.getType());
    }

    @Test
    void shouldRejectNullIdWhenReconstitutingMember()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Member.reconstitute(
                        null,
                        "John Smith",
                        "john@example.com",
                        MemberType.STANDARD
                )
        );

        assertEquals("Member id cannot be null.", exception.getMessage());
    }

    @Test
    void shouldRejectInvalidEmailWhenReconstitutingMember()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Member.reconstitute(
                        UUID.randomUUID(),
                        "John Smith",
                        "invalid-email",
                        MemberType.STANDARD
                )
        );

        assertEquals("Email format is invalid.", exception.getMessage());
    }

    @Test
    void shouldBeEqualWhenMembersHaveSameId()
    {
        UUID id = UUID.randomUUID();

        Member member1 = Member.reconstitute(
                id,
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Member member2 = Member.reconstitute(
                id,
                "John Smith Updated",
                "john.updated@example.com",
                MemberType.PREMIUM
        );

        assertEquals(member1, member2);
    }

    @Test
    void shouldNotBeEqualWhenMembersHaveDifferentsIds()
    {
        Member member1 = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Member member2 = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        assertNotEquals(member1, member2);
    }

    @Test
    void shouldHaveSameHashCodeWhenMembersHaveSameId()
    {
        UUID id = UUID.randomUUID();

        Member member1 = Member.reconstitute(
                id,
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Member member2 = Member.reconstitute(
                id,
                "John Smith Updated",
                "john.updated@example.com",
                MemberType.PREMIUM
        );

        assertEquals(member1, member2);
        assertEquals(member1.hashCode(), member2.hashCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "john@example.com",
            "JOHN@EXAMPLE.COM",
            "John@Example.com",
            "john@EXAMPLE.COM",
            "JOHN@example.com"
    })
    void shouldNormalizeEmailToLowerCase(String email)
    {
        Member member = new Member(
                "John Smith",
                email,
                MemberType.PREMIUM
        );

        assertEquals("john@example.com", member.getEmail());
    }

    @Test
    void shouldNormalizeEmailWhenReconstitutingMember()
    {
        UUID id = UUID.randomUUID();

        Member member = Member.reconstitute(
                id,
                "John Smith",
                "JOHN@EXAMPLE.COM",
                MemberType.PREMIUM
        );

        assertEquals(id, member.getId());
        assertEquals("john@example.com", member.getEmail());
    }
}
