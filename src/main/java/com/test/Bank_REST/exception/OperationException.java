package com.test.Bank_REST.exception;

import com.test.Bank_REST.dto.ExceptionDto;

public class OperationException extends RuntimeException{

    public OperationException(ExceptionDto ex) {
        super(ex.toString());
    }
}
