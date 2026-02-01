package com.bank.app.dto;

public class CreateUserRequest {
    private String blockchainAddress;

    public String getBlockchainAddress() {
        return blockchainAddress;
    }

    public void setBlockchainAddress(String blockchainAddress) {
        this.blockchainAddress = blockchainAddress;
    }
}
