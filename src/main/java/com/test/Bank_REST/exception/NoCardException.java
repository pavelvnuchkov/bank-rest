package com.test.Bank_REST.exception;

import com.test.Bank_REST.dto.ExceptionDto;

public class NoCardException extends RuntimeException{
    public NoCardException(ExceptionDto exceptionDto) {
        super(exceptionDto.toString());
    }
}
