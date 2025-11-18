package com.test.Bank_REST.exception;

import com.test.Bank_REST.dto.ExceptionDto;

public class IncorrectParametersException extends RuntimeException{
    public IncorrectParametersException(ExceptionDto ex) {
        super(ex.toString());
    }
}
