
package com.bank.app.controller;

import com.bank.app.service.BankSettlementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.BigInteger;

@RestController
@RequestMapping("/api/banks")
public class BankController {

  private final BankSettlementService svc;

  public BankController(BankSettlementService svc) {
    this.svc = svc;
  }

  @PostMapping("/settle")
  public String settle(@RequestParam Long from,
                     @RequestParam Long to,
                     @RequestParam BigDecimal amount) throws Exception {
   return svc.settle(from, to, amount);
  }
/*

  @PostMapping("/interbank/settle")
  public ResponseEntity<String> settle(
          @RequestParam String from,
          @RequestParam String to,
          @RequestParam BigInteger amount
  ) {
    String txHash = interbankBlockchainService.settle(from, to, amount);
    return ResponseEntity.ok(txHash);
  }
*/

}
