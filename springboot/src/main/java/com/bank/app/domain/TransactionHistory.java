
package com.bank.app.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
@Setter
@Getter
@Entity
public class TransactionHistory {
  @Id @GeneratedValue
  private Long id;

  private String eventType;
  private String fromAddress;
  private String toAddress;
  private BigDecimal amount;
  private Instant timestamp;
}
