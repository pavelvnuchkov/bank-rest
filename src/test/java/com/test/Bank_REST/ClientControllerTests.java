package com.test.Bank_REST;

import com.test.Bank_REST.controller.ClientController;
import com.test.Bank_REST.dto.CardDto;
import com.test.Bank_REST.dto.TransactionDto;
import com.test.Bank_REST.dto.UserDto;
import com.test.Bank_REST.entity.*;
import com.test.Bank_REST.exception.NoCardException;
import com.test.Bank_REST.exception.TransactionException;
import com.test.Bank_REST.repository.CardRepository;
import com.test.Bank_REST.repository.OperationRepository;
import com.test.Bank_REST.repository.TransactionRepository;
import com.test.Bank_REST.repository.UserDataRepository;
import com.test.Bank_REST.service.ClientService;
import com.test.Bank_REST.util.MappedDtoAndEntity;
import com.test.Bank_REST.util.MaskingNumberCardDto;
import io.jsonwebtoken.lang.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

class ClientControllerTests {

    private MaskingNumberCardDto masking;
    private MappedDtoAndEntity mappedDtoAndEntity;
    private CardRepository cardRepository;
    private UserDataRepository userDataRepository;
    private TransactionRepository transactionRepository;
    private OperationRepository operationRepository;
    private ClientService clientService;
    private ClientController clientController;
    private UserData userData;
    private UserData userData2;
    private Card card;
    private Card card2;

    @BeforeEach
    void setUp() {
        masking = new MaskingNumberCardDto();
        mappedDtoAndEntity = new MappedDtoAndEntity(masking);
        cardRepository = Mockito.mock(CardRepository.class);
        userDataRepository = Mockito.mock(UserDataRepository.class);
        transactionRepository = Mockito.mock(TransactionRepository.class);
        operationRepository = Mockito.mock(OperationRepository.class);
        clientService = new ClientService(masking, cardRepository, userDataRepository,
                transactionRepository, operationRepository, mappedDtoAndEntity);
        ReflectionTestUtils.setField(clientService, "countCardPerPage", 10);
        clientController = new ClientController(clientService);
        userData = new UserData();
        userData.setUserName("test");
        userData.setSurname("test");
        card = new Card();
        card.setId(1);
        card.setNumberCard(1111222233334444L);
        card.setClient(userData);
        card.setStatus(StatusCard.ACTIVE);
        card.setValidityPeriod("12/44");
        userData2 = new UserData();
        userData2.setUserName("test2");
        userData2.setSurname("test2");
        card2 = new Card();
        card2.setId(2);
        card2.setNumberCard(2222333344445555L);
        card2.setClient(userData2);
        card2.setStatus(StatusCard.ACTIVE);
        card2.setValidityPeriod("12/44");
    }

    @Test
    @DisplayName("Получение карты - позитивный")
    void getCardTest() {

        Mockito.when(cardRepository.findById(1)).thenReturn(Optional.of(card));
        ResponseEntity<CardDto> result = clientController.getCard(1);
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertEquals(result.getBody(), mappedDtoAndEntity.getCardDto(card));
    }

    @Test
    @DisplayName("Получение карты - негативный")
    void getCardExceptionTest() {

        Mockito.when(cardRepository.findById(10)).thenReturn(Optional.empty());
        Assertions.assertThrows(NoCardException.class, () -> {clientController.getCard(1);});
    }

    @Test
    @DisplayName("Перевод с карты на карту - позитивный")
    void transactionsTest() {
        TransactionDto transactionDto = new TransactionDto();
        transactionDto.setAmount(100.0);
        transactionDto.setFromCard(1);
        transactionDto.setToCard(2222333344445555L);
        Transaction transaction = new Transaction();
        transaction.setId(1);
        transaction.setAmount(transactionDto.getAmount());
        card2.setBalance(card2.getBalance() + transactionDto.getAmount());
        card.setBalance(card.getBalance() - transactionDto.getAmount());
        transaction.setFromCard(card);
        transaction.setToCard(card2);
        Mockito.when(cardRepository.findById(transactionDto.getFromCard())).thenReturn(Optional.of(card));
        Mockito.when(cardRepository.findByNumberCard(transactionDto.getToCard())).thenReturn(Optional.of(card2));
        Mockito.when(transactionRepository.save(Mockito.any(Transaction.class))).thenReturn(transaction);
        ResponseEntity<Integer> result = clientController.transaction(transactionDto);
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertEquals(1, result.getBody());
    }

    @Test
    @DisplayName("Перевод с карты на карту - Негативный")
    void transactionsExceptionTest() {
        TransactionDto transactionDto = new TransactionDto();
        transactionDto.setAmount(100.0);
        transactionDto.setFromCard(1);
        transactionDto.setToCard(2222333344445555L);
        Mockito.when(cardRepository.findById(transactionDto.getFromCard())).thenReturn(Optional.empty());
        Assertions.assertThrows(TransactionException.class, () -> {clientController.transaction(transactionDto);});
    }

    @Test
    @DisplayName("Заявка на блокировку карты - позитивный")
    void operationCardTest() {
        Mockito.when(cardRepository.findById(1)).thenReturn(Optional.of(card));

        Operation operation = new Operation();
        operation.setId(1);
        operation.setStatusOperation(StatusOperation.ACTUAL);
        operation.setIdCard(card);
        operation.setDateAppeals(LocalDateTime.now());
        operation.setStatusFromCard(card.getStatus());
        operation.setStatusToCard(StatusCard.BLOCKED);
        Mockito.when(operationRepository.save(Mockito.any(Operation.class))).thenReturn(operation);
        ResponseEntity<Integer> result = clientController.blockedCard(1);
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertEquals(result.getBody(), 1);
    }

    @Test
    @DisplayName("Заявка на блокировку карты - Негативный")
    void operationExceptionTest() {
        Mockito.when(cardRepository.findById(1)).thenReturn(Optional.empty());
        Assertions.assertThrows(NoCardException.class, () -> {clientController.blockedCard(1);});
    }

    @Test
    @DisplayName("Получение всех карт - позитивный")
    void getAllCardTest() {
        Mockito.when(userDataRepository.findByUserNameIgnoreCase(userData.getUserName())).thenReturn(Optional.of(userData));
        Mockito.when(cardRepository.findAllByClient_Id(userData.getId())).thenReturn(List.of(card));
        List<CardDto> cardList = clientService.getAllCard(userData.getUserName(), 1);
        Assertions.assertFalse(cardList.isEmpty());
        Assertions.assertEquals(1, cardList.size());
    }

    @Test
    @DisplayName("Получение всех карт - негативный")
    void getAllCardExceptionTest() {
        Mockito.when(userDataRepository.findByUserNameIgnoreCase(userData.getUserName())).thenReturn(Optional.empty());

        Assertions.assertThrows(RuntimeException.class, () -> {clientService.getAllCard(userData.getUserName(), 1);});
    }

    @Test
    @DisplayName("Получение баланса карты - позитивный")
    void getBalanceCardTest() {
        Mockito.when(cardRepository.findById(1)).thenReturn(Optional.of(card));

        Assertions.assertEquals(card.getBalance(), clientController.getBalance(1).getBody());
    }

    @Test
    @DisplayName("Получение баланса карты - негативный")
    void getBalanceCardExceptionTest() {
        Mockito.when(cardRepository.findById(1)).thenReturn(Optional.empty());

        Assertions.assertThrows(NoCardException.class, () -> {clientService.getBalance(1);});
    }
}
