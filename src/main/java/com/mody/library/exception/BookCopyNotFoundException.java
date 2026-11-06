package com.mody.library.exception;

public class BookCopyNotFoundException extends RuntimeException
{
    public BookCopyNotFoundException(String message) {
        super(message);
    }
}
