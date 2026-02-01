package com.bank.app.service;

import com.bank.app.blockchain.BlockchainService;
import com.bank.app.domain.UserAccount;
import com.bank.app.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class UserTransferService {

    private final UserAccountRepository userRepo;
    private final BlockchainService blockchainService;

    public UserTransferService(
            UserAccountRepository userRepo,
            BlockchainService blockchainService
    ) {
        this.userRepo = userRepo;
        this.blockchainService = blockchainService;
    }

    @Transactional
    public String transfer(Long fromUserId, Long toUserId, BigDecimal amount)
            throws Exception {

        if (fromUserId.equals(toUserId)) {
            throw new IllegalArgumentException("Sender and receiver cannot be the same");
        }

        UserAccount fromUser =
                userRepo.findById(fromUserId).orElseThrow();
        UserAccount toUser =
                userRepo.findById(toUserId).orElseThrow();

        // 1️⃣ Off-chain validations
        if (fromUser.getStablecoinBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient stablecoin balance");
        }

        // (Optional) daily limits can be enforced here

        // 2️⃣ ON-CHAIN settlement (custodial, bank-signed)
        String txn= blockchainService.transferToUser(fromUser.getBlockchainAddress(),
                toUser.getBlockchainAddress(),
                amount.toBigInteger()
        );

        // 3️⃣ Off-chain ledger update (same-bank internal settlement)
        fromUser.setStablecoinBalance(
                fromUser.getStablecoinBalance().subtract(amount)
        );

        toUser.setStablecoinBalance(
                toUser.getStablecoinBalance().add(amount)
        );

        userRepo.save(fromUser);
        userRepo.save(toUser);
        return txn;
    }
}

