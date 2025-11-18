package com.test.Bank_REST.exception;

import com.test.Bank_REST.dto.ExceptionDto;

public class TransactionException extends RuntimeException{

    public TransactionException(ExceptionDto ex) {
        super(ex.toString());
    }
}
