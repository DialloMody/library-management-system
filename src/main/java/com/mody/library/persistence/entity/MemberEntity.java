package com.mody.library.persistence.entity;

import com.mody.library.enums.MemberType;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "members",
uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_members_email",
                        columnNames = "email"
                )
})
public class MemberEntity
{
    @Id
    private UUID id;

    private String name;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    private MemberType type;

    protected MemberEntity() {}

    public MemberEntity(UUID id, String name, String email, MemberType type)
    {
        this.id = id;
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
}
