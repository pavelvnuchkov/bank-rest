package com.test.Bank_REST.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "card")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "user_data_id")
    private UserData client;

    @Column(name = "number_card")
    private long numberCard;

    @Column(name = "validity_period")
    private String validityPeriod;

    @Column(name = "balance", nullable = false)
    private double balance;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "enum")
    private StatusCard status;

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public UserData getClient() {
        return client;
    }

    public void setClient(UserData client) {
        this.client = client;
    }

    public long getNumberCard() {
        return numberCard;
    }

    public void setNumberCard(long numberCard) {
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
}
