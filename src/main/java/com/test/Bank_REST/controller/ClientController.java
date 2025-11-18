package com.test.Bank_REST.controller;

import com.test.Bank_REST.config.jwt.UserPrincipal;
import com.test.Bank_REST.dto.CardDto;
import com.test.Bank_REST.dto.ExceptionDto;
import com.test.Bank_REST.dto.OperationDto;
import com.test.Bank_REST.dto.TransactionDto;
import com.test.Bank_REST.entity.UserData;
import com.test.Bank_REST.exception.TransactionException;
import com.test.Bank_REST.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/client")
@Tag(name = "Bank_Rest")
@SecurityRequirement(name = "bearerAuth")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получение карты")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CardDto> getCard(@PathVariable("id") Integer id) {
        return new ResponseEntity<>(service.getCard(id), HttpStatus.OK);
    }

    @GetMapping("/all/{page}")
    @Operation(summary = "Получение всех карт клиента")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<CardDto>> getAllCard(@PathVariable Integer page) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return new ResponseEntity<>(service.getAllCard(userPrincipal.getName(), page), HttpStatus.OK);
    }

    @GetMapping("/balance/{id}")
    @Operation(summary = "Получение баланса карты")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Double> getBalance(@PathVariable("id") Integer id) {
        return new ResponseEntity<>(service.getBalance(id), HttpStatus.OK);
    }

    @PostMapping("/transaction")
    @Operation(summary = "Перевод с карты на карту")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Integer> transaction(@RequestBody TransactionDto transaction) {
        try {
            return new ResponseEntity<>(service.transactions(transaction), HttpStatus.OK);
        } catch (RuntimeException sql) {
            throw new TransactionException(new ExceptionDto(1, sql.getMessage()));
        }
    }

    @PatchMapping("/blocked/{id}")
    @Operation(summary = "Заявка на блокировку карты")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Integer> blockedCard(@PathVariable Integer id) {
        return new ResponseEntity<>(service.operationCard(id), HttpStatus.OK);
    }


}
