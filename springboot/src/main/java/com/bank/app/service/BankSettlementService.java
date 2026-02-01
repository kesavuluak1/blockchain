
package com.bank.app.service;

import com.bank.app.domain.Bank;
import com.bank.app.repository.BankRepository;
import com.bank.app.blockchain.InterbankBlockchainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class BankSettlementService {

  private final BankRepository repo;
  private final InterbankBlockchainService chain;

  public BankSettlementService(BankRepository repo, InterbankBlockchainService chain) {
    this.repo = repo;
    this.chain = chain;
  }

  @Transactional
  public String settle(Long fromId, Long toId, BigDecimal amt) throws Exception {
    Bank from = repo.findById(fromId).orElseThrow();
    Bank to = repo.findById(toId).orElseThrow();

    String hash= chain.settle(from.getBlockchainAddress(), to.getBlockchainAddress(), amt.toBigInteger());
    from.setSettlementBalance(from.getSettlementBalance().subtract(amt));
    to.setSettlementBalance(to.getSettlementBalance().add(amt));
    return hash;
  }
}
