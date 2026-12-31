package com.example.shop.service;


import com.example.shop.DTO.CustomerReponse;
import com.example.shop.DTO.CustomerRequest;
import com.example.shop.entity.Customer;
import com.example.shop.repository.CustomerRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CustomerService(
            CustomerRepository customerRepository,
            ApplicationEventPublisher eventPublisher) {

        this.customerRepository = customerRepository;
        this.eventPublisher = eventPublisher;
    }
 @Transactional
    public Customer registerCustomer(CustomerRequest request){

        Customer customer = new Customer();

        customer.setName(request.name());
        customer.setEmail(request.email());

        Customer savedCustomer = customerRepository.save(customer);

        eventPublisher.publishEvent(new ShopDataChangedEvent());

        return savedCustomer;    }

    public Customer addCustomer(Customer customer) {
        Customer savedCustomer = customerRepository.save(customer);

        eventPublisher.publishEvent(new ShopDataChangedEvent());

        return savedCustomer;    }

    @Transactional(readOnly = true)
    public List<CustomerReponse> getAllCustomer(){
        return customerRepository.findAll()
                .stream()
                .map(customer-> new CustomerReponse(
                        customer.getId(),
                        customer.getName(),
                        customer.getEmail(),
                        customer.getOrders().size()
                ))
                .toList();
    }

    public Customer getCustomerById(Long id){
        return customerRepository.findById(id)
                .orElseThrow(()->
                        new RuntimeException("Customer not found"));
    }




}
