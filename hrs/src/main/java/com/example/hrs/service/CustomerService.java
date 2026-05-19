package com.example.hrs.service;

import com.example.hrs.dto.request.CustomerRequest;
import com.example.hrs.dto.response.CustomerResponse;
import com.example.hrs.entity.Customer;
import java.util.NoSuchElementException;
import com.example.hrs.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .build();
        Customer saved = customerRepository.save(customer);
        return mapResponse(saved);
    }

    public CustomerResponse getCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .map(this::mapResponse)
                .orElseThrow(() -> new NoSuchElementException("Customer not found with id " + customerId));
    }

    public List<CustomerResponse> listCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapResponse)
                .collect(Collectors.toList());
    }

    public CustomerResponse updateCustomer(Long customerId, CustomerRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("Customer not found with id " + customerId));
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        Customer updated = customerRepository.save(customer);
        return mapResponse(updated);
    }

    public void deleteCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("Customer not found with id " + customerId));
        customerRepository.delete(customer);
    }

    private CustomerResponse mapResponse(Customer customer) {
        return CustomerResponse.builder()
                .customerId(customer.getCustomerId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .build();
    }
}
