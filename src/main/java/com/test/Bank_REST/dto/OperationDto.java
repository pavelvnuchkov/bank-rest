package com.test.Bank_REST.dto;

import com.test.Bank_REST.entity.StatusCard;
import com.test.Bank_REST.entity.StatusOperation;

import java.time.LocalDateTime;

public class OperationDto {

    private int idOperation;
    private int idCard;
    private StatusCard statusFromCard;
    private StatusCard statusToCard;
    private LocalDateTime date;
    private StatusOperation statusOperation;

    public int getIdOperation() {
        return idOperation;
    }

    public void setIdOperation(int idOperation) {
        this.idOperation = idOperation;
    }

    public int getIdCard() {
        return idCard;
    }

    public void setIdCard(int idCard) {
        this.idCard = idCard;
    }

    public StatusCard getStatusFromCard() {
        return statusFromCard;
    }

    public void setStatusFromCard(StatusCard statusFromCard) {
        this.statusFromCard = statusFromCard;
    }

    public StatusCard getStatusToCard() {
        return statusToCard;
    }

    public void setStatusToCard(StatusCard statusToCard) {
        this.statusToCard = statusToCard;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public StatusOperation getStatusOperation() {
        return statusOperation;
    }

    public void setStatusOperation(StatusOperation statusOperation) {
        this.statusOperation = statusOperation;
    }
}
