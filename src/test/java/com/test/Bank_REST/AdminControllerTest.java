package com.test.Bank_REST;

import com.test.Bank_REST.controller.AdminController;
import com.test.Bank_REST.dto.CardDto;
import com.test.Bank_REST.dto.OperationDto;
import com.test.Bank_REST.dto.UserDto;
import com.test.Bank_REST.entity.*;
import com.test.Bank_REST.exception.IncorrectParametersException;
import com.test.Bank_REST.exception.OperationException;
import com.test.Bank_REST.repository.CardRepository;
import com.test.Bank_REST.repository.OperationRepository;
import com.test.Bank_REST.repository.UserDataRepository;
import com.test.Bank_REST.service.AdminService;
import com.test.Bank_REST.util.MappedDtoAndEntity;
import com.test.Bank_REST.util.MaskingNumberCardDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

public class AdminControllerTest {

    private OperationRepository operationRepository;
    private MappedDtoAndEntity mappedDtoAndEntity;
    private MaskingNumberCardDto maskingNumberCardDto;
    private CardRepository cardRepository;
    private UserDataRepository userDataRepository;
    private AdminService adminService;
    private AdminController adminController;
    private Operation operation;
    private OperationDto operationDto;
    private Card card;
    private UserData userData;
    private CardDto cardDto;

    @BeforeEach
    void setUp() {
        operationRepository = Mockito.spy(OperationRepository.class);
        maskingNumberCardDto = Mockito.spy(MaskingNumberCardDto.class);
        mappedDtoAndEntity = new MappedDtoAndEntity(maskingNumberCardDto);
        cardRepository = Mockito.spy(CardRepository.class);
        userDataRepository = Mockito.spy(UserDataRepository.class);
        adminService = new AdminService(operationRepository, mappedDtoAndEntity, cardRepository, userDataRepository);
        adminController = new AdminController(adminService);
        userData = new UserData();
        userData.setUserName("test");
        userData.setSurname("test");
        card = new Card();
        card.setId(1);
        card.setNumberCard(1111222233334444L);
        card.setClient(userData);
        card.setStatus(StatusCard.ACTIVE);
        card.setValidityPeriod("12/44");
        operation = new Operation();
        operation.setId(1);
        operation.setStatusOperation(StatusOperation.ACTUAL);
        operation.setIdCard(card);
        operation.setStatusToCard(StatusCard.BLOCKED);
        operation.setStatusFromCard(StatusCard.BLOCKED);
        cardDto = new CardDto();
        cardDto.setBalance(200);
        cardDto.setClient(mappedDtoAndEntity.getClientDto(userData));
        cardDto.setId(1);
        cardDto.setNumberCard("1111222233334444");
    }
    @Test
    @DisplayName("Получение заявок на обработку карт - позитивный")
    public void getAllOperationTest() {
        Mockito.when(operationRepository.findAllByStatusOperation(StatusOperation.ACTUAL)).thenReturn(List.of(operation));
        ResponseEntity<List<OperationDto>> result = adminController.getAllOperation("actual");
        Assertions.assertEquals(1, result.getBody().size());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("Получение заявок на обработку карт - негативный")
    public void getAllOperationExceptionTest() {
        Mockito.when(operationRepository.findAllByStatusOperation(StatusOperation.ACTUAL)).thenReturn(List.of(operation));
        Assertions.assertThrows(IncorrectParametersException.class, () -> {adminController.getAllOperation("test");});
    }

    @Test
    @DisplayName("Блокировка карты - позитивный")
    public void blockingCardTest() {
        operationDto = mappedDtoAndEntity.getOperationDto(operation);
        Mockito.when(operationRepository.findById(operationDto.getIdOperation())).thenReturn(Optional.of(operation));
        Mockito.when(cardRepository.findById(operationDto.getIdCard())).thenReturn(Optional.of(card));
        ResponseEntity<Boolean> result = adminController.blockedCard(operationDto);
        Assertions.assertTrue(result.getBody());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("Блокировка карты - негативный")
    public void blockingCardExceptionTest() {
        operationDto = mappedDtoAndEntity.getOperationDto(operation);
        Mockito.when(operationRepository.findById(operationDto.getIdOperation())).thenReturn(Optional.empty());
        Assertions.assertThrows(OperationException.class, () -> {adminController.blockedCard(operationDto);});
    }

    @Test
    @DisplayName("Создание карты - позитивный")
    public void createCardTest() {
        Mockito.when(userDataRepository.findByUserNameIgnoreCaseAndSurnameIgnoreCase(cardDto.getClient().getName(), cardDto.getClient().getSurname()))
                .thenReturn(Optional.of(userData));
        Mockito.when(cardRepository.findByNumberCard(Long.valueOf(cardDto.getNumberCard()))).thenReturn(Optional.empty());
        Mockito.when(cardRepository.save(Mockito.any(Card.class))).thenReturn(card);
        ResponseEntity<Integer> result = adminController.createCard(cardDto);
        Assertions.assertEquals(1, result.getBody());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("Создание карты - негативный")
    public void createCardExceptionTest() {
        cardDto.setNumberCard("test");
        Assertions.assertThrows(IncorrectParametersException.class, () -> {adminController.createCard(cardDto);});
    }

    @Test
    @DisplayName("Удаление карты - позитивный")
    public void deleteCardTest() {
        Mockito.when(userDataRepository.findByUserNameIgnoreCaseAndSurnameIgnoreCase(cardDto.getClient().getName(), cardDto.getClient().getSurname()))
                .thenReturn(Optional.of(userData));
        Mockito.when(cardRepository.findByNumberCard(Long.valueOf(cardDto.getNumberCard()))).thenReturn(Optional.of(card));

        ResponseEntity<Boolean> result = adminController.deleteCard(cardDto);
        Assertions.assertTrue(result.getBody());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("Удаление карты - негативный")
    public void deleteCardExceptionTest() {
        cardDto.setNumberCard("test");
        Assertions.assertThrows(IncorrectParametersException.class, () -> {adminController.deleteCard(cardDto);});
    }

    @Test
    @DisplayName("Активация карты - позитивный")
    public void activationOperationTest() {
        Mockito.when(cardRepository.findById(1)).thenReturn(Optional.of(card));
        ResponseEntity<Boolean> result = adminController.activationCard(1);
        Assertions.assertTrue(result.getBody());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("Активация карты - негативный")
    public void activationOperationExceptionTest() {
        Mockito.when(cardRepository.findById(1)).thenReturn(Optional.empty());
        Assertions.assertThrows(OperationException.class, () -> {adminController.activationCard(10);});
    }

    @Test
    @DisplayName("Получение всех карт - позитивный")
    public void getAllCardTest() {
        Mockito.when(cardRepository.findAll()).thenReturn(List.of(card));
        ResponseEntity<List<CardDto>> result = adminController.getAllCard();
        Assertions.assertEquals(result.getBody().size(), 1);
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("Блокировка клиента - позитивный")
    public void deleteClientTest() {
        UserDto userDto = mappedDtoAndEntity.getClientDto(userData);
        Mockito.when(userDataRepository.findByUserNameIgnoreCaseAndSurnameIgnoreCase(userDto.getName()
                , userDto.getSurname())).thenReturn(Optional.of(userData));
        ResponseEntity<Boolean> result = adminController.deleteClient(userDto);
        Assertions.assertEquals(result.getBody(), true);
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("Блокировка клиента - негативный")
    public void deleteClientExceptionTest() {
        UserDto userDto = mappedDtoAndEntity.getClientDto(userData);
        Mockito.when(userDataRepository.findByUserNameIgnoreCaseAndSurnameIgnoreCase(userDto.getName()
                , userDto.getSurname())).thenReturn(Optional.empty());
        Assertions.assertThrows(IncorrectParametersException.class, () -> {adminController.deleteClient(userDto);});
    }





}
