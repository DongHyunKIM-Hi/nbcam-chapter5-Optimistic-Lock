package org.example.nbcamchapter5;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.example.nbcamchapter5.common.entity.Account;
import org.example.nbcamchapter5.domain.account.repository.AccountRepository;
import org.example.nbcamchapter5.domain.account.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OptimisticLockTest {

    @Autowired
    AccountRepository accountRepository;
    @Autowired
    AccountService accountService;

    @Test
    void 낙관적락_정상동작_테스트() throws InterruptedException {
        Account account = accountRepository.save(new Account(100));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        Runnable task = () -> accountService.withdrawWithRetry(account.getId(), 10);

        executor.submit(task);
        executor.submit(task);

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        Account result = accountRepository.findById(account.getId()).orElseThrow();
        System.out.println("최종 잔액: " + result.getBalance());
    }
}
