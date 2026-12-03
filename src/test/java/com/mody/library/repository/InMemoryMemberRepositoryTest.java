package com.mody.library.repository;

import com.mody.library.enums.MemberType;
import com.mody.library.model.Member;
import jakarta.validation.constraints.Null;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryMemberRepositoryTest
{
    private InMemoryMemberRepository repository;

    @BeforeEach
    void setUp()
    {
        repository = new InMemoryMemberRepository();
    }

    @Test
    void shouldSaveMember()
    {
        Member member = createMember();
        repository.save(member);

        List<Member> members = repository.findAll();

        assertEquals(1, members.size());
        assertTrue(members.contains(member));
    }

    @Test
    void shouldFindMemberById()
    {
        Member member = createMember();
        repository.save(member);

        Optional<Member> result = repository.findById(member.getId());

        assertTrue(result.isPresent());
        assertEquals(member, result.get());
    }

    @Test
    void shouldReturnEmptyWhenMemberDoesNotExist()
    {
        UUID id = UUID.randomUUID();
        Optional<Member> member = repository.findById(id);
        assertTrue(member.isEmpty());
    }

    @Test
    void shouldReturnAllMembers()
    {
        Member member1 = Member.reconstitute(
                UUID.randomUUID(),
                "Jane Smith",
                "jane@example.com",
                MemberType.STANDARD
        );

        Member member2 = Member.reconstitute(
                UUID.randomUUID(),
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );
        repository.save(member1);
        repository.save(member2);

        List<Member> members = repository.findAll();

        assertEquals(2, members.size());
        assertTrue(members.contains(member1));
        assertTrue(members.contains(member2));
    }

    @Test
    void shouldDeleteMember()
    {
        Member member = createMember();

        repository.save(member);
        assertEquals(1, repository.findAll().size());

        repository.delete(member.getId());
        assertEquals(0, repository.findAll().size());
    }

    @Test
    void shouldRejectNullMember()
    {
        Member member = null;

        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.save(member));
        assertEquals("Member cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullIdWhenFindingMember()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findById(null));
        assertEquals("Member ID cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullIdWhenDeletingMember()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.delete(null));
        assertEquals("Member ID cannot be null.", e.getMessage());
    }

    @Test
    void shouldReturnUnmodifiableListFromFindAll()
    {
        Member member = createMember();
        repository.save(member);

        List<Member> members = repository.findAll();

        assertThrows(UnsupportedOperationException.class, members::clear);
    }

    @Test
    void shouldReturnTrueWhenEmailExists()
    {
        Member member = createMember();
        repository.save(member);

        boolean exists = repository.existsByEmail(member.getEmail());

        assertTrue(exists);
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExists()
    {
        Member member = createMember();
        repository.save(member);

        boolean exists = repository.existsByEmail("unknown@example.com");

        assertFalse(exists);
    }

    @Test
    void shouldReturnTrueWhenEmailExistsIgnoringCase()
    {
        Member member = createMember();
        repository.save(member);

        boolean exists = repository.existsByEmail("JOHN@EXAMPLE.COM");

        assertTrue(exists);
    }

    @Test
    void shouldRejectNullEmailWhenCheckingExistence()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> repository.existsByEmail(null)
        );

        assertEquals("Email cannot be null.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankEmailWhenCheckingExistence()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> repository.existsByEmail("  ")
        );

        assertEquals("Email cannot be blank.", exception.getMessage());
    }

    private Member createMember()
    {
        return Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );
    }

}
