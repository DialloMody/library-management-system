package com.mody.library.jpaTest;

import com.mody.library.enums.MemberType;
import com.mody.library.model.Member;
import com.mody.library.persistence.entity.MemberEntity;
import com.mody.library.persistence.objectmapper.MemberMapper;
import com.mody.library.persistence.repository.LoanJpaRepository;
import com.mody.library.persistence.repository.MemberJpaRepository;
import com.mody.library.persistence.repositoryadapter.JpaMemberRepositoryAdapter;
import com.mody.library.repository.InMemoryMemberRepository;
import com.mody.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
                "jane@example",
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

}
