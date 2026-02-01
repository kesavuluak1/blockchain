
package com.bank.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

@Configuration
public class Web3Config {

    private final BlockchainProperties props;

    public Web3Config(BlockchainProperties props) {
        this.props = props;
    }

    @Bean
    public Web3j web3j() {
        return Web3j.build(
                new HttpService(props.getNetwork().getUrl())
        );
    }

    @Bean
    public Credentials credentials() {
        return Credentials.create(
                props.getBank().getPrivateKey()
        );
    }
}
