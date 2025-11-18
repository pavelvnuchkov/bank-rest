package com.test.Bank_REST.dto;

import com.test.Bank_REST.entity.StatusCard;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Null;

import java.util.Objects;

public class CardDto {

    @Null(groups = {NoId.class})
    @Schema(example = "null")
    private int id;
    private UserDto client;
    private String numberCard;
    private String validityPeriod;
    private double balance;
    private StatusCard status;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public UserDto getClient() {
        return client;
    }

    public void setClient(UserDto client) {
        this.client = client;
    }

    public String getNumberCard() {
        return numberCard;
    }

    public void setNumberCard(String numberCard) {
        this.numberCard = numberCard;
    }

    public String getValidityPeriod() {
        return validityPeriod;
    }

    public void setValidityPeriod(String validityPeriod) {
        this.validityPeriod = validityPeriod;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public StatusCard getStatus() {
        return status;
    }

    public void setStatus(StatusCard status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CardDto cardDto = (CardDto) o;
        return id == cardDto.id && Double.compare(balance, cardDto.balance) == 0 && Objects.equals(client, cardDto.client) && Objects.equals(numberCard, cardDto.numberCard) && Objects.equals(validityPeriod, cardDto.validityPeriod) && status == cardDto.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, client, numberCard, validityPeriod, balance, status);
    }

    @Override
    public String toString() {
        return "CardDto{" +
                "id=" + id +
                ", client=" + client +
                ", numberCard='" + numberCard + '\'' +
                ", validityPeriod='" + validityPeriod + '\'' +
                ", balance=" + balance +
                ", status=" + status +
                '}';
    }

    public interface NoId {}
}
