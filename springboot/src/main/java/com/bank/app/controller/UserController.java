
package com.bank.app.controller;

import com.bank.app.domain.UserAccount;
import com.bank.app.dto.CreateUserRequest;
import com.bank.app.service.TokenLifecycleService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final TokenLifecycleService svc;

  public UserController(TokenLifecycleService svc) {
    this.svc = svc;
  }


  @PostMapping
  public UserAccount createUser(@RequestBody CreateUserRequest request) {

    UserAccount user = new UserAccount();
    user.setBlockchainAddress(request.getBlockchainAddress());
    return svc.createUser(user);
  }

  /**
   * Optional: fetch user by id (debugging / verification)
   */
  @GetMapping("/{id}")
  public UserAccount getUser(@PathVariable Long id) {
    return svc.getUser(id).get();
  }

  @PostMapping("/{id}/deposit")
  public void deposit(@PathVariable Long id, @RequestParam BigDecimal amount) {
    svc.deposit(id, amount);
  }

  @PostMapping("/{id}/mint")
  public void mint(@PathVariable Long id, @RequestParam BigDecimal amount){

    try{
      svc.mint(id, amount);
    }catch (Exception e){
      System.out.println(e);
    }
  }

  @PostMapping("/{id}/burn")
  public void burn(@PathVariable Long id, @RequestParam BigDecimal amount) throws Exception {
    svc.burn(id, amount);
  }

  @PostMapping("/{id}/stablecoin")
  public void stablecoin(@PathVariable Long id, @RequestParam BigDecimal amount) throws Exception {
    svc.toStablecoin(id, amount);
  }

  @PostMapping("/{id}/interest")
  public void interest(@PathVariable Long id) {
    svc.accrueInterest(id);
  }
}
