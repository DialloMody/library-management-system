package com.mody.library.persistence.repository;

import com.mody.library.persistence.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookJpaRepository extends JpaRepository<BookEntity, String> {}
