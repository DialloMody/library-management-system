package com.mody.library.persistence.repositoryadapter;

import com.mody.library.model.Member;
import com.mody.library.persistence.entity.MemberEntity;
import com.mody.library.persistence.objectmapper.MemberMapper;
import com.mody.library.persistence.repository.MemberJpaRepository;
import com.mody.library.repository.MemberRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaMemberRepositoryAdapter implements MemberRepository
{
    private final MemberJpaRepository memberJpaRepository;
    private final MemberMapper memberMapper;

    public JpaMemberRepositoryAdapter(MemberJpaRepository memberJpaRepository, MemberMapper memberMapper)
    {
        this.memberJpaRepository = memberJpaRepository;
        this.memberMapper = memberMapper;
    }

    @Override
    public void save(Member member)
    {
        Objects.requireNonNull(member, "Member cannot be null.");

        MemberEntity memberEntity = memberMapper.toEntity(member);
        memberJpaRepository.save(memberEntity);
    }

    @Override
    public Optional<Member> findById(UUID id)
    {
        Objects.requireNonNull(id, "Member id cannot be null.");

        return memberJpaRepository.findById(id).map(memberMapper::toDomain);
    }

    @Override
    public List<Member> findAll()
    {
        return memberJpaRepository.findAll().stream().map(memberMapper::toDomain).toList();
    }

    @Override
    public void delete(UUID id)
    {
        Objects.requireNonNull(id, "Member id cannot be null.");

        if (memberJpaRepository.existsById(id))
        {
            memberJpaRepository.deleteById(id);
        }
        else
            {
            throw new IllegalStateException("Member not found.");
            }
    }
}
