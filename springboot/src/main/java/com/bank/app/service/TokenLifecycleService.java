
package com.bank.app.service;

import com.bank.app.domain.UserAccount;
import com.bank.app.repository.UserAccountRepository;
import com.bank.app.blockchain.BlockchainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class TokenLifecycleService {

  private final UserAccountRepository repo;
  private final BlockchainService chain;

  public TokenLifecycleService(UserAccountRepository repo, BlockchainService chain) {
    this.repo = repo;
    this.chain = chain;
  }

  @Transactional
  public void deposit(Long id, BigDecimal amt) {
    repo.findById(id).ifPresent(u -> u.setDepositBalance(u.getDepositBalance().add(amt)));
  }

  @Transactional
  public void mint(Long id, BigDecimal amt) throws Exception {
    UserAccount u = repo.findById(id).orElseThrow();
    chain.mint(u.getBlockchainAddress(), amt.toBigInteger());
    u.setDepositBalance(u.getDepositBalance().subtract(amt));
    u.setTokenizedBalance(u.getTokenizedBalance().add(amt));
  }

  @Transactional
  public void burn(Long id, BigDecimal amt) throws Exception {
    UserAccount u = repo.findById(id).orElseThrow();
    chain.burn(u.getBlockchainAddress(), amt.toBigInteger());
    u.setStablecoinBalance(u.getStablecoinBalance().subtract(amt));
    u.setTokenizedBalance(u.getTokenizedBalance().subtract(amt));
    u.setDepositBalance(u.getDepositBalance().add(amt));
  }

  @Transactional
  public void toStablecoin(Long id, BigDecimal amt) throws Exception {
    UserAccount u = repo.findById(id).orElseThrow();
    chain.convert(u.getBlockchainAddress(), amt.toBigInteger());
    u.setTokenizedBalance(u.getTokenizedBalance().subtract(amt));
    u.setStablecoinBalance(u.getStablecoinBalance().add(amt));
  }

  @Transactional
  public void accrueInterest(Long id) {
    UserAccount u = repo.findById(id).orElseThrow();
    if (u.getLastInterestApplied() == null ||
        !u.getLastInterestApplied().equals(LocalDate.now())) {
      u.setTokenizedBalance(u.getTokenizedBalance().multiply(new BigDecimal("1.0001")));
      u.setLastInterestApplied(LocalDate.now());
    }
  }

  public UserAccount createUser(UserAccount user) {
    return repo.save(user);
  }

  public Optional<UserAccount> getUser(Long id) {

    return repo.findById(id);
  }
}
