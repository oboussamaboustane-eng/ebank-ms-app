package ma.mundiapolis.ebankservice;

import ma.mundiapolis.ebankservice.entities.BankAccount;
import ma.mundiapolis.ebankservice.service.EBankService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.util.UUID;

@SpringBootApplication
@EnableFeignClients
public class EbankServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbankServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(EBankService eBankService) {
        return args -> {
            for (long i = 1; i <= 3; i++) {
                for (int j = 1; j <= 5; j++) {
                    BankAccount bankAccount = new BankAccount();
                    bankAccount.setId(UUID.randomUUID().toString());
                    bankAccount.setType(Math.random() > 0.5 ? "CURRENT_ACCOUNT" : "SAVING_ACCOUNT");
                    bankAccount.setBalance(1000 + Math.random() * 60000);
                    bankAccount.setCustomerId(i);
                    eBankService.saveBankAccount(bankAccount);
                }
            }
        };
    }
}