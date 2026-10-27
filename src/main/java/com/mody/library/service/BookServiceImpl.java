package com.mody.library.service;

import com.mody.library.exception.BookAlreadyExistsException;
import com.mody.library.model.Book;
import com.mody.library.repository.BookRepository;
import org.springframework.stereotype.Service;

@Service
public class BookServiceImpl implements BookService
{
    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository)
    {
        this.bookRepository = bookRepository;
    }

    @Override
    public Book add(Book book)
    {
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent())
        {
            throw new BookAlreadyExistsException("Book already exists.");
        }

        bookRepository.save(book);
        return book;
    }

    @Override
    public Book update(Book book)
    {
        throw new UnsupportedOperationException();
    }

    @Override
    public void delete(String isbn)
    {
        throw new UnsupportedOperationException();
    }
}
