package com.test.Bank_REST.exception;

import com.test.Bank_REST.dto.ExceptionDto;

public class NoProgramParameter extends RuntimeException {
    public NoProgramParameter(ExceptionDto ex) {
        super(ex.toString());
    }
}
