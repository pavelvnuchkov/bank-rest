package com.test.Bank_REST.controller;

import com.test.Bank_REST.dto.CardDto;
import com.test.Bank_REST.dto.ExceptionDto;
import com.test.Bank_REST.dto.OperationDto;
import com.test.Bank_REST.dto.UserDto;
import com.test.Bank_REST.exception.OperationException;
import com.test.Bank_REST.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/operations/{status}")
    @Operation(summary = "Получение заявок ACTUAL/PROCESSED (активные/обработанных)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OperationDto>> getAllOperation(@PathVariable String status) {
        return new ResponseEntity<>(adminService.getAllOperation(status), HttpStatus.OK);
    }

    @PostMapping("/card/blocking")
    @Operation(summary = "Блокировка карты")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> blockedCard(@RequestBody OperationDto operationDto) {
        try {
            return new ResponseEntity<>(adminService.blockingOperation(operationDto), HttpStatus.OK);
        } catch (RuntimeException e) {
            throw new OperationException(new ExceptionDto(11, "The operation is impossible."));
        }
    }

    @PatchMapping("/card/create")
    @Operation(summary = "Создание карты")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Integer> createCard(@Validated(CardDto.NoId.class) @RequestBody CardDto cardDto) {
            return new ResponseEntity<>(adminService.createCard(cardDto), HttpStatus.OK);
    }

    @DeleteMapping("/card/delete")
    @Operation(summary = "Удаление карты")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> deleteCard(@Validated(CardDto.NoId.class) @RequestBody CardDto cardDto) {
        return new ResponseEntity<>(adminService.deleteCard(cardDto), HttpStatus.OK);
    }

    @PatchMapping("/card/activation/{id}")
    @Operation(summary = "Активация карты")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> activationCard(@PathVariable Integer id) {
        try {
            return new ResponseEntity<>(adminService.activationOperation(id), HttpStatus.OK);
        } catch (RuntimeException e) {
            throw new OperationException(new ExceptionDto(11, "The operation is impossible."));
        }
    }

    @GetMapping("/card/all")
    @Operation(summary = "Получение всех карт")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CardDto>> getAllCard() {
        return new ResponseEntity<>(adminService.getAllCard(), HttpStatus.OK);
    }

    @DeleteMapping("/user/delete")
    @Operation(summary = "Удаление клиента")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> deleteClient(@RequestBody UserDto userDto) {
        return new ResponseEntity<>(adminService.deleteClient(userDto), HttpStatus.OK);
    }

}
