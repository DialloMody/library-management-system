package com.mody.library.repository;

import com.mody.library.model.Member;
import org.springframework.stereotype.Component;

import java.util.*;

public class InMemoryMemberRepository implements MemberRepository
{
    private final Map<UUID, Member> members = new HashMap<>();

    @Override
    public void save(Member member)
    {
        Objects.requireNonNull(member, "Member cannot be null.");
        members.put(member.getId(), member);
    }

    @Override
    public Optional<Member> findById(UUID id)
    {
        Objects.requireNonNull(id, "Member ID cannot be null.");
        return Optional.ofNullable(members.get(id));
    }

    @Override
    public List<Member> findAll()
    {
        return List.copyOf(members.values());
    }

    @Override
    public boolean existsByEmail(String email)
    {
        Objects.requireNonNull(email, "Email cannot be null.");

        if (email.isBlank()){ throw new IllegalArgumentException("Email cannot be blank."); }

        return members.values()
                .stream()
                .anyMatch(member -> member.getEmail().equalsIgnoreCase(email));
    }

    @Override
    public void delete(UUID id)
    {
        Objects.requireNonNull(id, "Member ID cannot be null.");
        members.remove(id);
    }
}
