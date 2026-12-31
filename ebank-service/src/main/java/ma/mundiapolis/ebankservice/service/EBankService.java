package ma.mundiapolis.ebankservice.service;

import ma.mundiapolis.ebankservice.clients.CustomerRestClient;
import ma.mundiapolis.ebankservice.entities.BankAccount;
import ma.mundiapolis.ebankservice.model.Customer;
import ma.mundiapolis.ebankservice.repository.BankAccountRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EBankService {

    private final BankAccountRepository bankAccountRepository;
    private final CustomerRestClient customerRestClient;

    public EBankService(BankAccountRepository bankAccountRepository, CustomerRestClient customerRestClient) {
        this.bankAccountRepository = bankAccountRepository;
        this.customerRestClient = customerRestClient;
    }

    @McpTool(description = "Get the list of all bank accounts with their customer")
    public List<BankAccount> getAllBankAccounts() {
        List<BankAccount> accounts = bankAccountRepository.findAll();
        accounts.forEach(acc -> {
            Customer customer = customerRestClient.findCustomerById(acc.getCustomerId());
            acc.setCustomer(customer);
        });
        return accounts;
    }

    @McpTool(description = "Get the bank accounts of one customer")
    public List<BankAccount> getBankAccountsByCustomerId(
            @McpToolParam(description = "The customer id") Long customerId) {
        return bankAccountRepository.findByCustomerId(customerId);
    }

    @McpTool(description = "Get one bank account by its id")
    public BankAccount getBankAccountById(@McpToolParam(description = "The bank account id (UUID)") String id) {
        BankAccount bankAccount = bankAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(String.format("Account %s not found", id)));
        Customer customer = customerRestClient.findCustomerById(bankAccount.getCustomerId());
        bankAccount.setCustomer(customer);
        return bankAccount;
    }

    @McpTool(description = "Create a new bank account for an existing customer")
    public BankAccount createBankAccount(
            @McpToolParam(description = "The initial balance") double balance,
            @McpToolParam(description = "The account type: CURRENT_ACCOUNT or SAVING_ACCOUNT") String type,
            @McpToolParam(description = "The id of the customer who owns the account") Long customerId) {
        BankAccount bankAccount = new BankAccount();
        bankAccount.setBalance(balance);
        bankAccount.setType(type);
        bankAccount.setCustomerId(customerId);
        return saveBankAccount(bankAccount);
    }

    public BankAccount saveBankAccount(BankAccount bankAccount) {
        if (bankAccount.getId() == null) {
            bankAccount.setId(UUID.randomUUID().toString());
        }
        if (bankAccount.getCreatedAt() == null) {
            bankAccount.setCreatedAt(new Date());
        }
        return bankAccountRepository.save(bankAccount);
    }
}