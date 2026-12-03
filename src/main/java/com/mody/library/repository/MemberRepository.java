package com.mody.library.repository;

import com.mody.library.model.Member;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberRepository
{
    void save(Member member);

    Optional<Member> findById(UUID id);

    List<Member> findAll();

    boolean existsByEmail(String email);

    void delete(UUID id);
}
