package com.mody.library.persistence.repository;

import com.mody.library.persistence.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MemberJpaRepository extends JpaRepository<MemberEntity, UUID>
{
    boolean existsByEmailIgnoreCase(String email);
}
