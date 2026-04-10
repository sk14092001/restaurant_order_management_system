package com.restaurantordermanagementsystem.roms.dto;

public class RazorpayOrderResponseDTO {

    private String razorpayOrderId;
    private Double amount;
    private String currency;
    private String keyId;

    public RazorpayOrderResponseDTO() {
    }

    public RazorpayOrderResponseDTO(String razorpayOrderId, Double amount, String currency, String keyId) {
        this.razorpayOrderId = razorpayOrderId;
        this.amount = amount;
        this.currency = currency;
        this.keyId = keyId;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getKeyId() {
        return keyId;
    }

    public void setKeyId(String keyId) {
        this.keyId = keyId;
    }
}
