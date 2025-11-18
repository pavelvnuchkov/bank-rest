package com.test.Bank_REST.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "operation")
public class Operation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "id_card")
    private Card idCard;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "enum")
    private StatusCard statusFromCard;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "enum")
    private StatusCard statusToCard;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "enum")
    private StatusOperation statusOperation;

    @Column(name ="data_appeals")
    private LocalDateTime dateAppeals;

    @Column(name = "data_processed")
    private LocalDateTime dateProcessed;

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public Card getIdCard() {
        return idCard;
    }

    public void setIdCard(Card idCard) {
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

    public StatusOperation getStatusOperation() {
        return statusOperation;
    }

    public void setStatusOperation(StatusOperation statusOperation) {
        this.statusOperation = statusOperation;
    }

    public LocalDateTime getDateAppeals() {
        return dateAppeals;
    }

    public void setDateAppeals(LocalDateTime dateAppeals) {
        this.dateAppeals = dateAppeals;
    }

    public LocalDateTime getDateProcessed() {
        return dateProcessed;
    }

    public void setDateProcessed(LocalDateTime dateProcessed) {
        this.dateProcessed = dateProcessed;
    }
}
