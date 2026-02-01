
package com.bank.app.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
@Entity
public class Bank {
  @Id @GeneratedValue
  private Long id;

  private String blockchainAddress;
  private BigDecimal settlementBalance = BigDecimal.ZERO;
}
