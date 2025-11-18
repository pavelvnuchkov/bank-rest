package com.test.Bank_REST.util;

import com.test.Bank_REST.dto.CardDto;
import com.test.Bank_REST.dto.UserDto;
import com.test.Bank_REST.dto.OperationDto;
import com.test.Bank_REST.entity.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MappedDtoAndEntity {

    private final MaskingNumberCardDto maskingNumberCardDto;

    public MappedDtoAndEntity(MaskingNumberCardDto maskingNumberCard) {
        this.maskingNumberCardDto = maskingNumberCard;
    }

    public OperationDto getOperationDto(Operation operation) {
        OperationDto operationDto = new OperationDto();
        operationDto.setIdOperation(operation.getId());
        operationDto.setStatusOperation(operation.getStatusOperation());
        operationDto.setDate(operation.getDateAppeals());
        operationDto.setIdCard(operation.getIdCard().getId());
        operationDto.setStatusToCard(operation.getStatusToCard());
        operationDto.setStatusFromCard(operation.getStatusFromCard());
        return operationDto;
    }

    public Operation getOperationEntity(OperationDto operationDto, Card card) {
        Operation operation = new Operation();
        operation.setIdCard(card);
        operation.setDateAppeals(operationDto.getDate());
        operation.setStatusOperation(operationDto.getStatusOperation());
        operation.setStatusToCard(operationDto.getStatusToCard());
        operation.setStatusFromCard(card.getStatus());
        operation.setDateProcessed(LocalDateTime.now());
        return operation;
    }

    public CardDto getCardDto(Card card) {
        CardDto cardDto = new CardDto();
        cardDto.setId(card.getId());
        cardDto.setBalance(card.getBalance());
        cardDto.setClient(getClientDto(card.getClient()));
        cardDto.setNumberCard(maskingNumberCardDto.maskingNumberCard(card.getNumberCard()));
        cardDto.setStatus(card.getStatus());
        cardDto.setValidityPeriod(card.getValidityPeriod());
        return cardDto;
    }

    public List<CardDto> getAllCardDto(List<Card> listCard) {
        List<CardDto> cardDtoList = new ArrayList<>();
        for (Card card : listCard) {
            cardDtoList.add(getCardDto(card));
        }
        return cardDtoList;
    }

    public UserDto getClientDto(UserData client) {
        UserDto clientDto = new UserDto();
        clientDto.setName(client.getUserName());
        clientDto.setSurname(client.getSurname());
        return clientDto;
    }
}
