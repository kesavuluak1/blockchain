
package com.bank.app.blockchain;

import com.bank.app.config.BlockchainProperties;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.Web3j;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.*;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.response.PollingTransactionReceiptProcessor;
import org.web3j.tx.response.TransactionReceiptProcessor;
import org.web3j.protocol.core.methods.request.Transaction;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


@Service
public class BlockchainService {

  private final Web3j web3j;
  private final Credentials credentials;
  private final String contractAddress;
  private final BigInteger gasPrice;
  private final BigInteger gasLimit;

  public BlockchainService(Web3j web3j,
                           Credentials credentials,
                           BlockchainProperties props) {   this.web3j = web3j;
    this.credentials = credentials;

    //this.contractAddress = System.getenv("STABLECOIN_CONTRACT_ADDRESS");
    this.contractAddress = props.getStablecoin().getContractAddress();
    if (contractAddress == null || contractAddress.isBlank()) {

      throw new IllegalStateException("STABLECOIN_CONTRACT_ADDRESS not set");
    }

    this.gasPrice = BigInteger.valueOf(props.getStablecoin().getGas().getPrice()); // 20 Gwei
    this.gasLimit = BigInteger.valueOf( props.getStablecoin().getGas().getLimit());
  }

  public String mint(String user, BigInteger amt) {
    Function fn = new Function(
            "mint",
            Arrays.asList(new Address(user), new Uint256(amt)),
            Collections.emptyList()
    );
    return executeTransaction(fn,user);
  }

  public String burn(String user, BigInteger amt) {
    Function fn = new Function(
            "burn",
            Arrays.asList(new Address(user), new Uint256(amt)),
            Collections.emptyList()
    );
    return executeTransaction(fn,user);
  }

  public String convert(String user, BigInteger amt) {
    Function fn = new Function(
            "convertToStablecoin",
            Arrays.asList(new Address(user), new Uint256(amt)),
            Collections.emptyList()
    );
    return executeTransaction(fn,user);
  }

  public String reconvert(String user, BigInteger amt) {
    Function fn = new Function(
            "reconvertToTokenized",
            Arrays.asList(new Address(user), new Uint256(amt)),
            Collections.emptyList()
    );
    return executeTransaction(fn,user);
  }

  public String transferToUser(String from, String to, BigInteger amt) {
    Function fn = new Function(
            "transfer user to user",
            Arrays.asList(new Address(from),
                    new Address(to), new Uint256(amt)),
            // transfer usually returns bool, but we don't need to decode for tx hash
            Collections.emptyList()
    );

    return executeTransaction(fn,to);
  }

  public String transfer(String to, BigInteger amt) {
    Function fn = new Function(
            "transfer",
            Arrays.asList(new Address(to), new Uint256(amt)),
            // transfer usually returns bool, but we don't need to decode for tx hash
            Collections.emptyList()
    );
    return executeTransaction(fn,to);
  }

  // read-only balanceOf
  public BigInteger balanceOf(String wallet) {
    Function fn = new Function(
            "balanceOf",
            Arrays.asList(new Address(wallet)),
            Arrays.asList(new TypeReference<Uint256>() {})
    );

    String encoded = FunctionEncoder.encode(fn);
    try {
      EthCall ethCall = web3j.ethCall(
              Transaction.createEthCallTransaction(credentials.getAddress(), contractAddress, encoded),
              DefaultBlockParameterName.LATEST
      ).send();

      if (ethCall.isReverted()) {
        throw new RuntimeException("balanceOf ethCall reverted: " + ethCall.getRevertReason());
      }

      List<Type> output = FunctionReturnDecoder.decode(ethCall.getValue(), fn.getOutputParameters());
      if (output.isEmpty()) return BigInteger.ZERO;
      return (BigInteger) output.get(0).getValue();

    } catch (Exception e) {
      throw new RuntimeException("balanceOf call failed", e);
    }
  }

  // ---------- helper: encode, send tx, wait receipt ----------
  private String executeTransaction(Function function, String toAddress) {
    String encoded = FunctionEncoder.encode(function);

    RawTransactionManager txManager = new RawTransactionManager(web3j, credentials);

    try {
      EthSendTransaction ethSend = txManager.sendTransaction(
              gasPrice,
              gasLimit,
              toAddress,
              encoded,
              BigInteger.ZERO
      );

      if (ethSend.hasError()) {
        throw new RuntimeException("Transaction send error: " + ethSend.getError().getMessage());
      }

      String txHash = ethSend.getTransactionHash();
      // wait for receipt
      PollingTransactionReceiptProcessor receiptProcessor =
              new PollingTransactionReceiptProcessor(web3j, 1000, 30); // poll every 1s, 30 attempts

      TransactionReceipt receipt = receiptProcessor.waitForTransactionReceipt(txHash);

      if (!receipt.isStatusOK()) {
        throw new RuntimeException("Transaction failed: status=" + receipt.getStatus());
      }

      return txHash;

    } catch (Exception e) {
      throw new RuntimeException("Failed to execute transaction", e);
    }
  }
}


