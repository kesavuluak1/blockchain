package com.bank.app.listener;

import com.bank.app.config.BlockchainProperties;
import com.bank.app.domain.TransactionHistory;
import com.bank.app.repository.TransactionHistoryRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.EventValues;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.tx.Contract;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Arrays;

@Component
public class TokenEventListener {

  private final Web3j web3j;
  private final TransactionHistoryRepository repository;
  private final String contractAddress;

  public TokenEventListener(
          Web3j web3j,
          TransactionHistoryRepository repository,
          BlockchainProperties props
  ) {
    this.web3j = web3j;
    this.repository = repository;
    this.contractAddress = props.getStablecoin().getContractAddress();
  }

    /* ==========================================================
       START LISTENERS
       ========================================================== */

  @PostConstruct
  public void start() {
    listenMinted();
    listenConverted();
    listenBurned();
  }

    /* ==========================================================
       MINTED EVENT
       ========================================================== */

  private void listenMinted() {
    Event event = new Event(
            "Minted",
            Arrays.asList(
                    new TypeReference<Address>(true) {},   // indexed user
                    new TypeReference<Uint256>() {}         // amount
            )
    );
    subscribe(event, "MINTED");
  }

    /* ==========================================================
       CONVERTED EVENT
       ========================================================== */

  private void listenConverted() {
    Event event = new Event(
            "Converted",
            Arrays.asList(
                    new TypeReference<Address>(true) {},   // indexed user
                    new TypeReference<Uint256>() {}         // amount
            )
    );
    subscribe(event, "CONVERTED");
  }

    /* ==========================================================
       BURNED EVENT
       ========================================================== */

  private void listenBurned() {
    Event event = new Event(
            "Burned",
            Arrays.asList(
                    new TypeReference<Address>(true) {},   // indexed user
                    new TypeReference<Uint256>() {}         // amount
            )
    );
    subscribe(event, "BURNED");
  }

    /* ==========================================================
       SHARED SUBSCRIBE LOGIC (Web3j 4.12.2 SAFE)
       ========================================================== */

  private void subscribe(Event event, String eventType) {

    EthFilter filter = new EthFilter(
            DefaultBlockParameterName.EARLIEST,  // ✅ Hardhat-safe
            DefaultBlockParameterName.LATEST,
            contractAddress
    );

    filter.addSingleTopic(EventEncoder.encode(event));

    web3j.ethLogFlowable(filter).subscribe(

            log -> handleEvent(event, log, eventType),

            error -> {
              System.err.println(
                      "Blockchain event listener error [" + eventType + "]"
              );
              error.printStackTrace();
            }
    );
  }

    /* ==========================================================
       EVENT HANDLER (Web3j 4.12.2 CORRECT)
       ========================================================== */

  private void handleEvent(Event event, Log log, String eventType) {

    EventValues ev =
            Contract.staticExtractEventParameters(event, log);

    if (ev == null) {
      return; // Defensive: ignore non-matching logs
    }

    String user =
            ev.getIndexedValues().get(0).getValue().toString();

    BigInteger amountBI =
            (BigInteger) ev.getNonIndexedValues().get(0).getValue();

    BigDecimal amount =
            amountBI == null ? BigDecimal.ZERO : new BigDecimal(amountBI);

    TransactionHistory history = new TransactionHistory();
    history.setEventType(eventType);
    history.setFromAddress("BLOCKCHAIN");
    history.setToAddress(user);
    history.setAmount(amount);
    history.setTimestamp(Instant.now());

    repository.save(history);

    System.out.println(
            "Captured event [" + eventType + "] user=" + user +
                    " amount=" + amount
    );
  }
}
