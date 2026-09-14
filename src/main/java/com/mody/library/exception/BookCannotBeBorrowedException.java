package com.mody.library.exception;

public class BookCannotBeBorrowedException extends RuntimeException
{
    public BookCannotBeBorrowedException(String message) {
        super(message);
    }
}
