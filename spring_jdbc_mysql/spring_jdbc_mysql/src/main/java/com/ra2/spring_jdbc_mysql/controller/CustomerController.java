package com.ra2.spring_jdbc_mysql.controller;

import com.ra2.spring_jdbc_mysql.model.Customer;
import com.ra2.spring_jdbc_mysql.repository.CustomerRepository;
import com.ra2.spring_jdbc_mysql.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired
    private CustomerService service;

    @PostMapping("/add_initial_users")
    public String addInitialUsers() {
        int count = service.populateInitialCustomers();
        return String.format("%d usuaris inicials afegits (abans /init_db).", count);
    }

    @PostMapping
    public String createCostumers() {
        return service.createInitialCustomerList();
    }

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable Long id) {
        try {
            Customer customer = service.findById(id);
            return ResponseEntity.ok(customer);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomerById(@PathVariable Long id, @RequestBody Customer customerDetails) {
        try {
            Customer updatedCustomer = service.updateComplete(id, customerDetails);
            return ResponseEntity.ok(updatedCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartialCustomer(@PathVariable Long id, @RequestBody Customer partialDetails) {
        try {
            Customer updatedCustomer = service.updatePartial(id, partialDetails.getName(), partialDetails.getAge());
            return ResponseEntity.ok(updatedCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable Long id) {
        try {
            String message = service.deleteById(id);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/{user_id}/image")
    public ResponseEntity<?> uploadCustomerImage(
            @PathVariable("user_id") Long id,
            @RequestParam("imageFile") MultipartFile imageFile) {
        if (!imageFile.getOriginalFilename().toLowerCase().endsWith(".jpg")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Només s'accepten imatges .jpg");
        }

        try {
            String imageUrl = service.uploadImage(id, imageFile);

            return ResponseEntity.ok("Imatge pujada correctament. URL: " + imageUrl);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error en el servidor al guardar la imatge: " + e.getMessage());
        }
    }

    @PostMapping("/upload-csv")
    public ResponseEntity<String> uploadCsvFile(
            @RequestParam("csvFile") MultipartFile csvFile) {
        if (csvFile.isEmpty() || !csvFile.getOriginalFilename().toLowerCase().endsWith(".csv")) {
            return ResponseEntity.badRequest().body("ERROR: Per favor, puja un archiu CSV vàlid");
        }

        try {
            String resultMessage = service.uploadCsv(csvFile);

            return ResponseEntity.ok(resultMessage);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("ERROR al processar o guardar el fitxer CSV: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("ERROR inesperat durant la càrrega massiva: " + e.getMessage());
        }
    }

    @PostMapping("/upload-json")
    public ResponseEntity<String> uploadJsonFile(
            @RequestParam("jsonFile") MultipartFile jsonFile) {

        if (jsonFile.isEmpty() || !jsonFile.getOriginalFilename().toLowerCase().endsWith(".json")) {
            return ResponseEntity.badRequest().body("ERROR: Per favor, puja un arxiu JSON vàlid (.json).");
        }

        try {
            String resultMessage = service.uploadJson(jsonFile);

            return ResponseEntity.ok(resultMessage); //[cite: 108]

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al processar o guardar el fitxer JSON: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error inesperat durant la càrrega massiva JSON: " + e.getMessage());
        }
    }
}