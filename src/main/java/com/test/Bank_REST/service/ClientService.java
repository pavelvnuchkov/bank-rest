package com.test.Bank_REST.service;

import com.test.Bank_REST.dto.CardDto;
import com.test.Bank_REST.dto.ExceptionDto;
import com.test.Bank_REST.dto.TransactionDto;
import com.test.Bank_REST.entity.*;
import com.test.Bank_REST.exception.NoCardException;
import com.test.Bank_REST.exception.NoValidatedCardException;
import com.test.Bank_REST.exception.OperationException;
import com.test.Bank_REST.repository.CardRepository;
import com.test.Bank_REST.repository.UserDataRepository;
import com.test.Bank_REST.repository.OperationRepository;
import com.test.Bank_REST.repository.TransactionRepository;
import com.test.Bank_REST.util.MappedDtoAndEntity;
import com.test.Bank_REST.util.MaskingNumberCardDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ClientService {

    @Value("${count.card.per.page}")
    private int countCardPerPage;

    private final MaskingNumberCardDto masking;
    private final CardRepository cardRepository;
    private final UserDataRepository clientRepository;
    private final TransactionRepository transactionRepository;
    private final OperationRepository operationRepository;
    private final MappedDtoAndEntity mappedDtoAndEntity;

    public ClientService(MaskingNumberCardDto masking, CardRepository cardRepository, UserDataRepository clientRepository,
                         TransactionRepository transactionRepository, OperationRepository operationRepository,
                         MappedDtoAndEntity mappedDtoAndEntity) {
        this.masking = masking;
        this.cardRepository = cardRepository;
        this.clientRepository = clientRepository;
        this.transactionRepository = transactionRepository;
        this.operationRepository = operationRepository;
        this.mappedDtoAndEntity = mappedDtoAndEntity;
    }

    public CardDto getCard(Integer id) {
        Optional<Card> card = cardRepository.findById(id);
        if (card.isEmpty()) {
            throw new NoCardException(new ExceptionDto(2, "The card with this id was not found!"));
        }
        if (!validationsCard(card.get())){
            throw new NoValidatedCardException(new ExceptionDto(2, "The card is not being validated."));
        }
        return mappedDtoAndEntity.getCardDto(card.get());
    }

    @Transactional
    public Integer transactions(TransactionDto transactionDto) throws RuntimeException {
        Optional<Card> fromCard = cardRepository.findById(transactionDto.getFromCard());
        Optional<Card> toCard = cardRepository.findByNumberCard(transactionDto.getToCard());
        if (fromCard.isEmpty() || toCard.isEmpty()) {
            throw new NoCardException(new ExceptionDto(5, "The card with this id was not found!"));
        }
        if (!validationsCard(fromCard.get()) && !validationsCard(toCard.get())) {
            throw new NoValidatedCardException(new ExceptionDto(5, "The card is not being validated."));
        }
        toCard.get().setBalance(toCard.get().getBalance() + transactionDto.getAmount());
        cardRepository.save(toCard.get());
        fromCard.get().setBalance(fromCard.get().getBalance() - transactionDto.getAmount());
        cardRepository.save(fromCard.get());
        Transaction transaction = new Transaction();
        transaction.setAmount(transactionDto.getAmount());
        transaction.setFromCard(fromCard.get());
        transaction.setToCard(toCard.get());
        Transaction tr = transactionRepository.save(transaction);
        return tr.getId();
    }

    public Integer operationCard(Integer id) {
        Optional<Card> card = cardRepository.findById(id);
        if (card.isEmpty()) {
            throw new NoCardException(new ExceptionDto(6, "The card with this id was not found!"));
        }
        if (card.get().getStatus() == StatusCard.BLOCKED) {
            throw new OperationException(new ExceptionDto(6, "The operation is impossible. The card is already blocked."));
        }
        Operation operation = new Operation();
        operation.setStatusOperation(StatusOperation.ACTUAL);
        operation.setIdCard(card.get());
        operation.setDateAppeals(LocalDateTime.now());
        operation.setStatusFromCard(card.get().getStatus());
        operation.setStatusToCard(StatusCard.BLOCKED);
        return operationRepository.save(operation).getId();
    }

    public List<CardDto> getAllCard(String name, Integer page) {
        UserData client = clientRepository.findByUserNameIgnoreCase(name).orElseThrow(() -> new RuntimeException("Нет такого клиента"));
        int startIndex = (countCardPerPage * page) - countCardPerPage;
        List<Card> listCard = cardRepository.findAllByClient_Id(client.getId());
        if (listCard.isEmpty()) {
            throw new NoCardException(new ExceptionDto(3, "The card with this id was not found!"));
        }
        return listCard.stream().skip(startIndex).limit(countCardPerPage).map(mappedDtoAndEntity::getCardDto).toList();
    }

    public Double getBalance(Integer id) {
        Optional<Card> card = cardRepository.findById(id);
        if (card.isEmpty()) {
            throw new NoCardException(new ExceptionDto(4, "The card with this id was not found!"));
        }
        return card.get().getBalance();
    }

    private boolean validationsCard(Card card) {
        LocalDateTime time = LocalDateTime.now();
        int yearNow = Integer.parseInt(String.valueOf(time.getYear()).substring(2));
        int cardMonth = Integer.parseInt(card.getValidityPeriod().substring(0, 2));
        int cardYear = Integer.parseInt(card.getValidityPeriod().substring(3));
        if (card.getStatus().equals(StatusCard.BLOCKED)) {
            return false;
        }
        if (yearNow < cardYear) {
            return true;
        }
        if (time.getYear() == cardYear && cardMonth > time.getMonth().getValue()) {
            return true;
        }
        card.setStatus(StatusCard.EXPIRED);
        cardRepository.save(card);
        return false;
    }


}
