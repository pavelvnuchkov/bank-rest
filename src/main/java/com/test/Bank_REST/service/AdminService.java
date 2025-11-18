package com.test.Bank_REST.service;

import com.test.Bank_REST.dto.CardDto;
import com.test.Bank_REST.dto.ExceptionDto;
import com.test.Bank_REST.dto.OperationDto;
import com.test.Bank_REST.dto.UserDto;
import com.test.Bank_REST.entity.*;
import com.test.Bank_REST.exception.IncorrectParametersException;
import com.test.Bank_REST.exception.NoCardException;
import com.test.Bank_REST.repository.CardRepository;
import com.test.Bank_REST.repository.UserDataRepository;
import com.test.Bank_REST.repository.OperationRepository;
import com.test.Bank_REST.util.MappedDtoAndEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    private final OperationRepository operationRepository;
    private final MappedDtoAndEntity mappedDtoAndEntity;
    private final CardRepository cardRepository;
    private final UserDataRepository userDataRepository;

    public AdminService(OperationRepository operationRepository, MappedDtoAndEntity mappedDtoAndEntity,
                        CardRepository cardRepository, UserDataRepository clientRepository) {
        this.operationRepository = operationRepository;
        this.mappedDtoAndEntity = mappedDtoAndEntity;
        this.cardRepository = cardRepository;
        this.userDataRepository = clientRepository;
    }

    public List<OperationDto> getAllOperation(String status) {
        StatusOperation statusOperation = null;
        if (status.equals("actual")) {
            statusOperation = StatusOperation.ACTUAL;
        } else if (status.equals("processed")) {
            statusOperation = StatusOperation.PROCESSED;
        } else {
            throw new IncorrectParametersException(new ExceptionDto(10, "Incorrect parameter"));
        }
        List<Operation> operationList = operationRepository.findAllByStatusOperation(statusOperation);
        return operationList.stream().map(mappedDtoAndEntity::getOperationDto).toList();
    }

    @Transactional
    public Boolean blockingOperation(OperationDto operationDto) throws RuntimeException {
        Optional<Operation> operation = operationRepository.findById(operationDto.getIdOperation());
        if (operation.isEmpty()) {
            throw new IncorrectParametersException(new ExceptionDto(10, "Incorrect parameter"));
        }
        Optional<Card> card = cardRepository.findById(operationDto.getIdCard());
        if (card.isEmpty()) {
            throw new NoCardException(new ExceptionDto(11, "The card with this id was not found!"));
        }
        card.get().setStatus(operation.get().getStatusToCard());
        cardRepository.save(card.get());
        operation.get().setDateProcessed(LocalDateTime.now());
        operation.get().setStatusOperation(StatusOperation.PROCESSED);
        operationRepository.save(operation.get());
        return true;
    }

    public Integer createCard(CardDto cardDto) {
        if (!cardDto.getNumberCard().matches("\\d+") || cardDto.getNumberCard().length() != 16) {
            throw new IncorrectParametersException(new ExceptionDto(12, "Incorrect card parameters."));
        }
        Optional<UserData> client = userDataRepository.findByUserNameIgnoreCaseAndSurnameIgnoreCase(cardDto.getClient().getName()
                , cardDto.getClient().getSurname());
        if (client.isEmpty()){
            throw new IncorrectParametersException(new ExceptionDto(12, "Such an owner is not registered."));
        }
        Optional<Card> card = cardRepository.findByNumberCard(Long.valueOf(cardDto.getNumberCard()));
        if (card.isPresent()) {
            throw new IncorrectParametersException(new ExceptionDto(12, "Such a map already exists."));
        }
        LocalDate localDate = LocalDate.now().plusYears(2);
        String year = String.valueOf(localDate.getYear()).substring(2);
        Card newCard = new Card();
        newCard.setClient(client.get());
        newCard.setNumberCard(Long.parseLong(cardDto.getNumberCard()));
        newCard.setStatus(StatusCard.ACTIVE);
        newCard.setValidityPeriod(localDate.getMonth().getValue() + "/" + year);
        newCard.setBalance(cardDto.getBalance());
        return cardRepository.save(newCard).getId();
    }

    // В данном методе производится удаление карты я это реализовал с помощью ограничений
    // для таблицы transaction SET NULL (вместо удалённого значения ставится null),
    // для таблицы operation CASCADE (связные записи так же удаляются).
    // Можно было сделать и другим способом. Ну удалять, а только помечать, что удалено.
    // Тогда у нас бы хранилась вся история операций.
    // Есть ещё и другой способ добавить в таблицы дополнительные поля с номерами карт и тогда можно было бы удалять id,
    // а история операций продолжала-бы сохранять актуальную информацию, но это привело бы к избыточности информации.
    // И так как в задании было указано, что нужно именно удалить я решил эту функцию реализовать так.
    public Boolean deleteCard(CardDto cardDto) {
        if (!cardDto.getNumberCard().matches("\\d+") || cardDto.getNumberCard().length() != 16) {
            throw new IncorrectParametersException(new ExceptionDto(12, "Incorrect card parameters."));
        }
        Optional<UserData> client = userDataRepository.findByUserNameIgnoreCaseAndSurnameIgnoreCase(cardDto.getClient().getName(),
                cardDto.getClient().getSurname());
        if (client.isEmpty()){
            throw new IncorrectParametersException(new ExceptionDto(12, "Such an owner is not registered."));
        }
        Optional<Card> card = cardRepository.findByNumberCard(Long.valueOf(cardDto.getNumberCard()));
        if (card.isEmpty()) {
            throw new NoCardException(new ExceptionDto(12, "The card with this id was not found!"));
        }
        cardRepository.delete(card.get());
        return true;
    }

    @Transactional
    public Boolean activationOperation(Integer id) throws RuntimeException {
        Optional<Card> card = cardRepository.findById(id);
        if (card.isEmpty()) {
            throw new IncorrectParametersException(new ExceptionDto(10, "Incorrect parameter"));
        }
        Operation operation = new Operation();
        operation.setDateAppeals(LocalDateTime.now());
        operation.setDateProcessed(LocalDateTime.now());
        operation.setIdCard(card.get());
        operation.setStatusFromCard(card.get().getStatus());
        operation.setStatusToCard(StatusCard.ACTIVE);
        operation.setStatusOperation(StatusOperation.PROCESSED);
        card.get().setStatus(StatusCard.ACTIVE);
        cardRepository.save(card.get());
        operationRepository.save(operation);
        return true;
    }

    public List<CardDto> getAllCard() {
        List<Card> cardList = cardRepository.findAll();
        return mappedDtoAndEntity.getAllCardDto(cardList);
    }

    public Boolean deleteClient(UserDto userDto) {
        UserData userData = userDataRepository.findByUserNameIgnoreCaseAndSurnameIgnoreCase(userDto.getName(), userDto.getSurname())
                .orElseThrow(() -> new IncorrectParametersException(new ExceptionDto(13, "There is no client with such data.")));
        userData.setStatus(StatusUser.REMOTE);
        userDataRepository.save(userData);
        return true;
    }
}
