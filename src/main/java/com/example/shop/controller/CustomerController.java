package com.example.shop.controller;


import com.example.shop.DTO.CustomerReponse;
import com.example.shop.DTO.CustomerRequest;
import com.example.shop.entity.Customer;
import com.example.shop.service.CustomerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerSevice;

    public CustomerController(CustomerService customerService){
        this.customerSevice=customerService;
    }

    @PostMapping("/register")
    public Customer registerCustomer(
            @RequestBody CustomerRequest request){
        return customerSevice.registerCustomer(request);
    }

    @GetMapping
    public List<CustomerReponse> getAllCustomer() {
        return customerSevice.getAllCustomer();
    }

}
