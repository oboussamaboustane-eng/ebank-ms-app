package ma.mundiapolis.customerservice.service;

import lombok.AllArgsConstructor;
import ma.mundiapolis.customerservice.entities.Customer;
import ma.mundiapolis.customerservice.repository.CustomerRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CustomerService {
    private CustomerRepository customerRepository;

    @McpTool(description = "Get the list of all bank customers (id, name, email)")
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @McpTool(description = "Find one customer by its id")
    public Customer findCustomerById(@McpToolParam(description = "The customer id") Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    // Le LLM ne fournit pas d'id : il est genere par la base
    @McpTool(description = "Create a new customer with a name and an email")
    public Customer createCustomer(
            @McpToolParam(description = "The customer name") String name,
            @McpToolParam(description = "The customer email") String email) {
        return saveCustomer(Customer.builder().name(name).email(email).build());
    }

    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }
}