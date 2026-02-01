package com.bank.app.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "blockchain")
public class BlockchainProperties {

    private Network network;
    private Stablecoin stablecoin;
    private Bank bank;
    private Interbank interbank;
    private Gas gas;

    /* ================== INNER CLASSES ================== */

    public static class Network {
        private String url;

        public String getUrl() {
            return url;
        }
        public void setUrl(String url) {
            this.url = url;
        }
    }

    public static class Stablecoin {
        private String contractAddress;
        private Gas gas;

        public String getContractAddress() {
            return contractAddress;
        }
        public void setContractAddress(String contractAddress) {
            this.contractAddress = contractAddress;
        }

        public Gas getGas() {
            return gas;
        }
        public void setGas(Gas gas) {
            this.gas = gas;
        }
    }

    public static class Interbank {
        private String contractAddress;
        private Gas gas;

        public String getContractAddress() {
            return contractAddress;
        }
        public void setContractAddress(String contractAddress) {
            this.contractAddress = contractAddress;
        }

        public Gas getGas() {
            return gas;
        }
        public void setGas(Gas gas) {
            this.gas = gas;
        }
    }

    public static class Bank {
        private String privateKey;

        public String getPrivateKey() {
            return privateKey;
        }
        public void setPrivateKey(String privateKey) {
            this.privateKey = privateKey;
        }
    }

    public static class Gas {
        private Long price;
        private Long limit;

        public Long getPrice() {
            return price;
        }
        public void setPrice(Long price) {
            this.price = price;
        }

        public Long getLimit() {
            return limit;
        }
        public void setLimit(Long limit) {
            this.limit = limit;
        }
    }

    /* ================== GETTERS / SETTERS ================== */

    public Network getNetwork() {
        return network;
    }
    public void setNetwork(Network network) {
        this.network = network;
    }

    public Stablecoin getStablecoin() {
        return stablecoin;
    }
    public void setStablecoin(Stablecoin stablecoin) {
        this.stablecoin = stablecoin;
    }

    public Bank getBank() {
        return bank;
    }
    public void setBank(Bank bank) {
        this.bank = bank;
    }

    public Interbank getInterbank() {
        return interbank;
    }
    public void setInterbank(Interbank interbank) {
        this.interbank = interbank;
    }

    public Gas getGas() {
        return gas;
    }
    public void setGas(Gas gas) {
        this.gas = gas;
    }
}
