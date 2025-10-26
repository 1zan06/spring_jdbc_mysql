package com.ra2.spring_jdbc_mysql.controller;

import com.ra2.spring_jdbc_mysql.model.Customer;
import com.ra2.spring_jdbc_mysql.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired
    private CustomerRepository repository;

    @PostMapping("/add_initial_users")
    public String addInitialUsers() {
        int count = repository.populateInitialCustomers();
        return String.format("%d usuaris inicials afegits (abans /init_db).", count);
    }


    @PostMapping
    public String createCustomers() {
        List<Customer> newCustomers = Arrays.asList(
                new Customer("Alumne1", "Desc. 1", 20, "DAM"),
                new Customer("Alumne2", "Desc. 2", 21, "ASIX"),
                new Customer("Alumne3", "Desc. 3", 22, "DAW"),
                new Customer("Alumne4", "Desc. 4", 23, "DAM"),
                new Customer("Alumne5", "Desc. 5", 24, "ASIX"),
                new Customer("Alumne6", "Desc. 6", 25, "DAW"),
                new Customer("Alumne7", "Desc. 7", 26, "DAM"),
                new Customer("Alumne8", "Desc. 8", 27, "ASIX"),
                new Customer("Alumne9", "Desc. 9", 28, "DAW"),
                new Customer("Alumne10", "Desc. 10", 29, "DAM")
        );

        newCustomers.forEach(repository::save);

        return "S'han inserit 10 alumnats correctament.";
    }

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        List<Customer> customers = repository.findAll();
        return ResponseEntity.ok(customers);
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable Long id) {
        Optional<Customer> customer = repository.findById(id);

        if (customer.isPresent()) {
            return ResponseEntity.ok(customer.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer amb ID " + id + " no trobat.");
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateCompleteCustomer(@PathVariable Long id, @RequestBody Customer customerDetails) {
        Optional<Customer> existingCustomer = repository.findById(id);

        if (existingCustomer.isPresent()) {
            customerDetails.setId(id);
            repository.updateComplete(customerDetails);

            Optional<Customer> updatedCustomer = repository.findById(id);

            return ResponseEntity.ok(updatedCustomer.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer amb ID " + id + " no trobat per actualitzar.");
        }
    }


    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartialCustomer(@PathVariable Long id, @RequestBody Customer partialDetails) {
        Optional<Customer> existingCustomer = repository.findById(id);

        if (existingCustomer.isPresent()) {
            repository.updatePartial(id, partialDetails.getName(), partialDetails.getAge());

            Optional<Customer> updatedCustomer = repository.findById(id);

            return ResponseEntity.ok(updatedCustomer.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer amb ID " + id + " no trobat per actualitzar parcialment.");
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable Long id) {
        int deletedRows = repository.deleteById(id);

        if (deletedRows > 0) {
            return ResponseEntity.ok("Customer amb ID " + id + " eliminat correctament.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer amb ID " + id + " no trobat.");
        }
    }
}