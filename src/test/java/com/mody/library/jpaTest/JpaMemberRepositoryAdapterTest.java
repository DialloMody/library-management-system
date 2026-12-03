package com.mody.library.jpaTest;

import com.mody.library.enums.MemberType;
import com.mody.library.exception.DuplicateMemberEmailException;
import com.mody.library.model.Member;
import com.mody.library.persistence.entity.MemberEntity;
import com.mody.library.persistence.objectmapper.MemberMapper;
import com.mody.library.persistence.repository.LoanJpaRepository;
import com.mody.library.persistence.repository.MemberJpaRepository;
import com.mody.library.persistence.repositoryadapter.JpaMemberRepositoryAdapter;
import com.mody.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class JpaMemberRepositoryAdapterTest
{
    @Autowired
    private LoanJpaRepository loanJpaRepository;

    @Autowired
    private MemberJpaRepository memberJpaRepository;

    @Autowired
    private MemberMapper memberMapper;

    private MemberRepository memberRepository;

    @BeforeEach
    void setUp()
    {
        loanJpaRepository.deleteAll();
        memberRepository = new  JpaMemberRepositoryAdapter(memberJpaRepository, memberMapper);
        memberJpaRepository.deleteAll();
    }

    @Test
    void shouldSaveAndFindMember()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        Optional<Member> result = memberRepository.findById(member.getId());

        assertTrue(result.isPresent());

        Member loadedMember = result.get();

        assertEquals(member.getId(), loadedMember.getId());
        assertEquals(member.getName(), loadedMember.getName());
        assertEquals(member.getEmail(), loadedMember.getEmail());
        assertEquals(member.getType(), loadedMember.getType());
    }

    @Test
    void shouldSaveAndFindAllMembers()
    {
        Member member1 = new Member(
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Member member2 = new Member(
                "Jane Fonda",
                "jane@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member1);
        memberRepository.save(member2);

        List<Member> members = memberRepository.findAll();

        assertEquals(2, members.size());
        assertTrue(members.contains(member1));
        assertTrue(members.contains(member2));
    }

    @Test
    void shouldDeleteMember()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        assertTrue(memberRepository.findById(member.getId()).isPresent());

        memberRepository.delete(member.getId());

        assertTrue(memberRepository.findById(member.getId()).isEmpty());
    }

    @Test
    void shouldReturnTrueWhenEmailExists()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.PREMIUM
        );

        memberRepository.save(member);

        boolean exists = memberRepository.existsByEmail(member.getEmail());

        assertTrue(exists);
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        boolean exists = memberRepository.existsByEmail("unknown@example.com");

        assertFalse(exists);
    }

    @Test
    void shouldReturnTrueWhenEmailExistsIgnoringCase()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        boolean exists = memberRepository.existsByEmail("JOHN@EXAMPLE.COM");

        assertTrue(exists);
    }

    @Test
    void shouldRejectNullEmailWhenCheckingExistence()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> memberRepository.existsByEmail(null)
        );

        assertEquals("Email cannot be null.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankEmailWhenCheckingExistence()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> memberRepository.existsByEmail("  ")
        );

        assertEquals("Email cannot be blank.", exception.getMessage());
    }

    @Test
    void shouldRejectDuplicateEmailAtDatabaseLevel()
    {
        MemberEntity member1 = new MemberEntity(
                UUID.randomUUID(),
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        MemberEntity member2 = new MemberEntity(
                UUID.randomUUID(),
                "Jane Fonda",
                "john@example.com",
                MemberType.PREMIUM
        );

        memberJpaRepository.saveAndFlush(member1);

        assertThrows(
                DataIntegrityViolationException.class,
                () -> memberJpaRepository.save(member2)
        );

        assertEquals(1, memberJpaRepository.count());
    }

    @Test
    void shouldRejectDuplicateEmailAfterNormalization()
    {
        Member member1 = new Member(
                "John Smith",
                "john@example.com",
                MemberType.PREMIUM
        );

        Member member2 = new Member(
                "Jane Smith",
                "JOHN@EXAMPLE.COM",
                MemberType.STANDARD
        );

        memberRepository.save(member1);

        assertThrows(
                DuplicateMemberEmailException.class,
                () -> memberRepository.save(member2)
        );
    }

    @Test
    void shouldTranslateDuplicateEmailConstraintViolation()
    {
        Member member1 = new Member(
                "John Smith",
                "john@example.com",
                MemberType.PREMIUM
        );

        Member member2 = new Member(
                "Jane Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member1);

        DuplicateMemberEmailException exception = assertThrows(
                DuplicateMemberEmailException.class,
                () -> memberRepository.save(member2)
        );

        assertEquals("Email is already registered.", exception.getMessage());
    }

    @Test
    void shouldNotTranslateUnrelatedDataIntegrityViolation()
    {
        Member member = new Member(
                "a".repeat(256),
                "john@example.com",
                MemberType.PREMIUM
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> memberRepository.save(member)
        );
    }

}
