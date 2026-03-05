package addy.test1.service;

import addy.test1.dto.response.StatementEntry;
import addy.test1.model.Account;
import addy.test1.model.Transaction;
import addy.test1.repository.AccountRepository;
import addy.test1.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatementService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public Page<StatementEntry> getStatement(String accountNumber, LocalDate from, LocalDate to, Pageable pageable) {
        log.debug("Запрос выписки для счета: {} с {} по {}", accountNumber, from, to);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Счет не найден: " + accountNumber));

        LocalDateTime fromDateTime = from.atStartOfDay();
        LocalDateTime toDateTime = to.plusDays(1).atStartOfDay();

        Page<Transaction> transactions = transactionRepository.getStatement(accountNumber, fromDateTime, toDateTime, pageable);

        List<Transaction> allTransactionsInPeriod = transactionRepository
                .findAllByAccountAndDateRange(accountNumber, fromDateTime, toDateTime);

        allTransactionsInPeriod.sort(Comparator.comparing(Transaction::getCreatedAt));

        BigDecimal startBalance = calculateStartBalance(account, allTransactionsInPeriod, fromDateTime);

        List<StatementEntry> entries = new ArrayList<>();
        BigDecimal runningBalance = startBalance;
        List<Transaction> transactionsForDisplay = new ArrayList<>(transactions.getContent());
        transactionsForDisplay.sort(Comparator.comparing(Transaction::getCreatedAt));

        for (Transaction t : transactionsForDisplay) {
            String operationType = t.getFromAccount().equals(accountNumber) ? "DEBIT" : "CREDIT";
            BigDecimal amount = t.getAmount();

            if ("DEBIT".equals(operationType)) {
                runningBalance = runningBalance.subtract(amount);
            } else {
                runningBalance = runningBalance.add(amount);
            }

            entries.add(new StatementEntry(t.getCreatedAt(), operationType, amount, runningBalance));
        }

        entries.sort(Comparator.comparing(StatementEntry::createdAt).reversed());

        log.debug("Найдено {} записей для счета {}", entries.size(), accountNumber);
        return new PageImpl<>(entries, pageable, transactions.getTotalElements());
    }

    private BigDecimal calculateStartBalance(Account account, List<Transaction> transactions, LocalDateTime fromDateTime) {
        BigDecimal totalChange = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            if (t.getFromAccount().equals(account.getAccountNumber())) {
                totalChange = totalChange.subtract(t.getAmount());
            } else if (t.getToAccount().equals(account.getAccountNumber())) {
                totalChange = totalChange.add(t.getAmount());
            }
        }

        return account.getBalance().subtract(totalChange);
    }
}