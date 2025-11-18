package com.test.Bank_REST.util;

import com.test.Bank_REST.dto.CardDto;
import com.test.Bank_REST.entity.Card;

import java.util.ArrayList;
import java.util.List;

public class MaskingNumberCardDto {

    private final int MASK_LENGTH = 12;
    private final String MASK = "**** **** **** ";

    public String maskingNumberCard(Long number) {
        String numberString = String.valueOf(number);
        return MASK + numberString.substring(MASK_LENGTH);
    }


}
