package com.mody.library.service;

import com.mody.library.model.Book;

public interface BookService
{
    Book add(Book book);

    Book update(Book book);

    void delete(String isbn);
}
