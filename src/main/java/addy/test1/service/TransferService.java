package addy.test1.service;

import addy.test1.dto.request.TransferRequest;
import addy.test1.dto.response.TransferResponse;
import addy.test1.exception.BusinessException;
import addy.test1.model.Account;
import addy.test1.model.Transaction;
import addy.test1.model.enums.Status;
import addy.test1.model.enums.TransactionStatus;
import addy.test1.repository.AccountRepository;
import addy.test1.repository.TransactionRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public TransferResponse transfer(TransferRequest request) {

        if (request.fromAccount().equals(request.toAccount())) {
            throw new BusinessException("Счета должны быть разными");
        }

        Account from = accountRepository.findByAccountNumber(request.fromAccount())
                .orElseThrow(() -> new BusinessException("Счет отправителя не найден"));

        Account to = accountRepository.findByAccountNumber(request.toAccount())
                .orElseThrow(() -> new BusinessException("Счет получателя не найден"));

        if (from.getStatus() != Status.ACTIVE || to.getStatus() != Status.ACTIVE) {
            throw new BusinessException("Один из счетов не активен");
        }

        if (from.getBalance().compareTo(request.amount()) < 0) {
            throw new BusinessException("Недостаточно средств");
        }

        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));

        accountRepository.save(from);
        accountRepository.save(to);

        Transaction transaction = new Transaction();
        transaction.setFromAccount(request.fromAccount());
        transaction.setToAccount(request.toAccount());
        transaction.setAmount(request.amount());
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);

        log.info("Transfer success: {} -> {} amount={}",
                request.fromAccount(),
                request.toAccount(),
                request.amount());

        return new TransferResponse("SUCCESS", "Перевод выполнен");
    }
}