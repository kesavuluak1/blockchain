package com.bank.app.blockchain;

import com.bank.app.config.BlockchainProperties;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.response.PollingTransactionReceiptProcessor;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;

@Service
public class InterbankBlockchainService {

  private final Web3j web3j;
  private final Credentials credentials;
  private final String contractAddress;
  private final BigInteger gasPrice;
  private final BigInteger gasLimit;

  public InterbankBlockchainService(
          Web3j web3j,
          Credentials credentials,
          BlockchainProperties props
  ) {
    this.web3j = web3j;
    this.credentials = credentials;

    this.contractAddress = props.getInterbank().getContractAddress();
    if (contractAddress == null || contractAddress.isBlank()) {
      throw new IllegalStateException("INTERBANK_CONTRACT_ADDRESS not set");
    }

    this.gasPrice = BigInteger.valueOf(props.getInterbank().getGas().getPrice());
    this.gasLimit = BigInteger.valueOf(props.getInterbank().getGas().getLimit());
  }

  /**
   * Calls Solidity:
   * settle(address from, address to, uint256 amount)
   */
  public String settle(String from, String to, BigInteger amount) {

    // 1️⃣ Build function definition
    Function function = new Function(
            "settle",
            Arrays.asList(
                    new Address(from),
                    new Address(to),
                    new Uint256(amount)
            ),
            Collections.emptyList()
    );

    // 2️⃣ Encode function call
    String encodedFunction = FunctionEncoder.encode(function);

    // 3️⃣ Send transaction
    RawTransactionManager txManager =
            new RawTransactionManager(web3j, credentials);

    try {
      EthSendTransaction tx = txManager.sendTransaction(
              gasPrice,
              gasLimit,
              contractAddress,
              encodedFunction,
              BigInteger.ZERO
      );

      if (tx.hasError()) {
        throw new RuntimeException(
                "Interbank settle failed: " + tx.getError().getMessage()
        );
      }

      String txHash = tx.getTransactionHash();

      // 4️⃣ Wait for receipt (banking-grade confirmation)
      PollingTransactionReceiptProcessor receiptProcessor =
              new PollingTransactionReceiptProcessor(web3j, 1000, 30);

      TransactionReceipt receipt =
              receiptProcessor.waitForTransactionReceipt(txHash);

      if (!receipt.isStatusOK()) {
        throw new RuntimeException(
                "Interbank settle reverted. Tx: " + txHash
        );
      }

      return txHash;

    } catch (Exception e) {
      throw new RuntimeException("Interbank settlement failed", e);
    }
  }
}
