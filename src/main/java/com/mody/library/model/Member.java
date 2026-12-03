package com.mody.library.model;

import com.mody.library.enums.MemberType;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public class Member
{
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UUID id;
    private final String name;
    private final String email;
    private final MemberType type;

    public Member( String name, String email, MemberType type)
    {
        this(UUID.randomUUID(), name, email, type);
    }


    private Member(
            UUID id,
            String name,
            String email,
            MemberType type)
    {
        Objects.requireNonNull(id, "Member id cannot be null.");
        Objects.requireNonNull(name, "Name cannot be null.");
        Objects.requireNonNull(type, "Member type cannot be null.");

        if (name.isBlank())
        {
            throw new IllegalArgumentException("Name cannot be blank.");
        }

        validateEmail(email);

        this.id = id;
        this.name = name;
        this.email = email.toLowerCase(Locale.ROOT);
        this.type = type;
    }

    public static Member reconstitute(
            UUID id,
            String name,
            String email,
            MemberType type)
    {
        return new Member(id, name, email, type);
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

    private static void validateEmail(String email)
    {
        Objects.requireNonNull(email, "Email cannot be null.");

        if (email.isBlank())
        {
            throw new IllegalArgumentException("Email cannot be blank.");
        }

        if (!EMAIL_PATTERN.matcher(email).matches())
        {
            throw new IllegalArgumentException("Email format is invalid.");
        }
    }
}
