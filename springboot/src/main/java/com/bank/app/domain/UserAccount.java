
package com.bank.app.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Setter
@Getter
public class UserAccount {
  @Id @GeneratedValue
  private Long id;

  private String blockchainAddress;

  private BigDecimal depositBalance = BigDecimal.ZERO;
  private BigDecimal tokenizedBalance = BigDecimal.ZERO;
  private BigDecimal stablecoinBalance = BigDecimal.ZERO;

  private BigDecimal dailyTransferLimit = new BigDecimal("50000");
  private BigDecimal dailyTransferred = BigDecimal.ZERO;
  private BigDecimal maxStablecoinBalance = new BigDecimal("100000");

  private LocalDate lastLimitReset;
  private LocalDate lastInterestApplied;

  public void resetDailyLimits() {
    if (lastLimitReset == null || !lastLimitReset.equals(LocalDate.now())) {
      dailyTransferred = BigDecimal.ZERO;
      lastLimitReset = LocalDate.now();
    }
  }
}
