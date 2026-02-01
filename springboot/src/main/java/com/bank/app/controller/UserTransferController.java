package com.bank.app.controller;

import com.bank.app.dto.UserTransferRequest;
import com.bank.app.service.UserTransferService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class UserTransferController {

    private final UserTransferService service;

    public UserTransferController(UserTransferService service) {
        this.service = service;
    }

    @PostMapping("/user")
    public String transfer(@RequestBody UserTransferRequest request)
            throws Exception {

       return service.transfer(
                request.getFromUserId(),
                request.getToUserId(),
                request.getAmount()
        );
    }
}
