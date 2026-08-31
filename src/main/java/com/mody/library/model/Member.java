package com.mody.library.model;

import com.mody.library.enums.MemberType;

import java.util.Objects;
import java.util.UUID;

public class Member
{
    private final UUID id;
    private final String name;
    private final String email;
    private final MemberType type;

    public Member( String name, String email, MemberType type)
    {
        Objects.requireNonNull(name, "Name cannot be null.");
        Objects.requireNonNull(email, "Email cannot be null.");
        Objects.requireNonNull(type, "Member type cannot be null.");


        if (name.isBlank())
        {
            throw new IllegalArgumentException("Name cannot be blank.");
        }

        if (email.isBlank())
        {
            throw new IllegalArgumentException("Email cannot be blank.");
        }

        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.type = type;
    }

    public UUID getId()
    {
        return id;
    }

    public String getName()
    {
        return name;
    }

    public String getEmail()
    {
        return email;
    }

    public MemberType getType()
    {
        return type;
    }

    @Override
    public boolean equals(Object o)
    {
        if (!(o instanceof Member member)) return false;
        return Objects.equals(id, member.id);
    }

    @Override
    public int hashCode()
    {
        return Objects.hashCode(id);
    }
}
