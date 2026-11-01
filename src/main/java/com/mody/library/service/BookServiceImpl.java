package com.mody.library.service;

import com.mody.library.exception.BookAlreadyExistsException;
import com.mody.library.exception.BookNotFoundException;
import com.mody.library.model.Book;
import com.mody.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.Objects;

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
        Objects.requireNonNull(book, "Book cannot be null.");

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
        Objects.requireNonNull(book, "Book cannot be null.");

        String isbn = book.getIsbn();

        if (bookRepository.findByIsbn(isbn).isEmpty())
        {
            throw new BookNotFoundException("Book not found.");
        }

        bookRepository.save(book);

        return book;

    }

    @Override
    public void delete(String isbn)
    {
        if (bookRepository.findByIsbn(isbn).isEmpty())
        {
            throw new BookNotFoundException("Book not found.");
        }

        bookRepository.delete(isbn);
    }
}
