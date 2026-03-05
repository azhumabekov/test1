package addy.test1.config;

import addy.test1.model.Account;
import addy.test1.model.enums.Status;
import addy.test1.model.Transaction;
import addy.test1.model.enums.TransactionStatus;
import addy.test1.repository.AccountRepository;
import addy.test1.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataBase implements CommandLineRunner {

    private  final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public void run(String... args) throws Exception {

        if (accountRepository.count() == 0) {
            Account acc1 = new Account(null, "616", BigDecimal.valueOf(1000), Status.ACTIVE);
            Account acc2 = new Account(null, "115", BigDecimal.valueOf(500), Status.ACTIVE);
            accountRepository.save(acc1);
            accountRepository.save(acc2);

            Transaction tx1 = new Transaction();
            tx1.setFromAccount("616");
            tx1.setToAccount("115");
            tx1.setAmount(BigDecimal.valueOf(200));
            tx1.setStatus(TransactionStatus.SUCCESS);
            tx1.setCreatedAt(LocalDateTime.now().minusDays(2));

            Transaction tx2 = new Transaction();
            tx2.setFromAccount("654321");
            tx2.setToAccount("123456");
            tx2.setAmount(BigDecimal.valueOf(50));
            tx2.setStatus(TransactionStatus.SUCCESS);
            tx2.setCreatedAt(LocalDateTime.now().minusDays(1));

            transactionRepository.save(tx1);
            transactionRepository.save(tx2);

            System.out.println("Test accounts and transactions loaded");

        }
    }
}
