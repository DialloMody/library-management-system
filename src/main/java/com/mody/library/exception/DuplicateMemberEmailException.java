package com.mody.library.exception;

public class DuplicateMemberEmailException extends IllegalStateException
{
    public DuplicateMemberEmailException(String message) {
        super(message);
    }
}
