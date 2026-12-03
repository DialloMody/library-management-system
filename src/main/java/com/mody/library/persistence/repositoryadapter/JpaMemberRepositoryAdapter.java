package com.mody.library.persistence.repositoryadapter;

import com.mody.library.exception.DuplicateMemberEmailException;
import com.mody.library.model.Member;
import com.mody.library.persistence.entity.MemberEntity;
import com.mody.library.persistence.objectmapper.MemberMapper;
import com.mody.library.persistence.repository.MemberJpaRepository;
import com.mody.library.repository.MemberRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class JpaMemberRepositoryAdapter implements MemberRepository
{
    private static final String EMAIL_UNIQUE_CONSTRAINT = "UK_MEMBERS_EMAIL";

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

        try {
            memberJpaRepository.saveAndFlush(memberEntity);
        }
        catch (DataIntegrityViolationException exception)
        {
            if (isDuplicateEmailViolation(exception))
            {
                throw new DuplicateMemberEmailException("Email is already registered.");
            }
            throw exception;
        }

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
    public boolean existsByEmail(String email)
    {
        Objects.requireNonNull(email, "Email cannot be null.");

        if (email.isBlank()) { throw new IllegalArgumentException("Email cannot be blank."); }

        return memberJpaRepository.existsByEmailIgnoreCase(email);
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

    private boolean isDuplicateEmailViolation(Throwable exception)
    {
        Throwable cause = exception;

        while (cause != null)
        {
            if (cause instanceof ConstraintViolationException violation)
            {
                String constraintName = violation.getConstraintName();

                return "23505".equals(violation.getSQLState())
                        && matchesEmailConstraint(violation.getConstraintName());
            }

            cause = cause.getCause();
        }

        return false;
    }

    private boolean matchesEmailConstraint(String constraintName)
    {
        if (constraintName == null)
        {
            return false;
        }

        String normalizedName = constraintName.toUpperCase(Locale.ROOT);

        String name = normalizedName.split("\\s+", 2)[0];

        int separatorIndex = name.lastIndexOf('.');

        String unqualifiedName = name.substring(separatorIndex + 1);

        return EMAIL_UNIQUE_CONSTRAINT.equals(unqualifiedName);
    }
}
