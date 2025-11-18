package com.test.Bank_REST.exception;

import com.test.Bank_REST.dto.ExceptionDto;

public class NoValidatedCardException extends RuntimeException{
    public NoValidatedCardException(ExceptionDto ex) {
        super(ex.toString());
    }
}
