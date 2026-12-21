package com.errday.junit.chapter1.part2.tags;

import java.util.ArrayList;
import java.util.List;

public class CustomerRepository {
    private List<Customer> customers = new ArrayList<>();

    public boolean contains(String name) {
        if (name == null) {
            throw new IllegalArgumentException("name must not be null");
        }

        return customers.stream()
                .anyMatch(customer -> customer.getName().equals(name));
    }

    public void persist(Customer customer) {
        customers.add(customer);
    }
}
