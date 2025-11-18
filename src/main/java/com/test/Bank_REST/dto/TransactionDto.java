package com.test.Bank_REST.dto;

public class TransactionDto {

    private int fromCard;
    private Long toCard;
    private double amount;


    public int getFromCard() {
        return fromCard;
    }

    public void setFromCard(int fromCard) {
        this.fromCard = fromCard;
    }

    public Long getToCard() {
        return toCard;
    }

    public void setToCard(Long toCard) {
        this.toCard = toCard;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                ", toCard=" + toCard +
                ", fromCard=" + fromCard +
                ", amount=" + amount +
                '}';
    }
}
