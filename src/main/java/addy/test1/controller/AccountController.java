package addy.test1.controller;

import addy.test1.dto.response.StatementEntry;
import addy.test1.model.Account;
import addy.test1.repository.AccountRepository;
import addy.test1.service.StatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final StatementService statementService;
    private final AccountRepository accountRepository;

    @GetMapping("/{accountNumber}/statement")
    public ResponseEntity<Page<StatementEntry>> getStatement(
            @PathVariable String accountNumber,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(statementService.getStatement(accountNumber, from, to, pageable));
    }

    @GetMapping
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }
}
