package com.mody.library.persistence.repository;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.model.BookCopy;
import com.mody.library.persistence.entity.BookCopyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookCopyJpaRepository extends JpaRepository<BookCopyEntity, UUID>
{
    List<BookCopyEntity> findByBook_Isbn(String isbn);

    Optional<BookCopyEntity> findByBook_IsbnAndStatus(String isbn,  BookCopyStatus status);
}
