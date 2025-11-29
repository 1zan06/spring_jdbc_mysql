package com.ra2.spring_jdbc_mysql.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ra2.spring_jdbc_mysql.dto.CustomerDataDTO;
import com.ra2.spring_jdbc_mysql.dto.UserJsonDTO;
import com.ra2.spring_jdbc_mysql.model.Customer;
import com.ra2.spring_jdbc_mysql.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository repository;

    private Customer getCustomerByIdOrThrow(Long id) {
        Optional<Customer> customer = repository.findById(id);

        if (customer.isPresent()) {
            throw new RuntimeException("Customer amb ID " + id + " no trobat.");
        }
        return customer.get();
    }

    private void validateCustomer(Customer customer) {
        if (customer.getName() == null || customer.getName().trim().length() < 3) {
            throw new IllegalArgumentException("El nom ha de tenir mínim 3 caràcters.");
        }
    }

    public int populateInitialCustomers() {
        return repository.populateInitialCustomers();
    }

    public String createInitialCustomerList() {
        List<Customer> newCustomers = List.of(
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

        newCustomers.forEach(this::save);

        return "S'han inserit els 10 alumnats correctament.";
    }

    public List<Customer> findAll() {
        return repository.findAll();
    }

    public Customer findById(Long id) {
        return getCustomerByIdOrThrow(id);
    }

    public int save(Customer customer) {
        validateCustomer(customer);
        return repository.save(customer);
    }

    public Customer updateComplete(Long id, Customer customerDetails) {
        getCustomerByIdOrThrow(id);

        validateCustomer(customerDetails);

        customerDetails.setId(id);
        repository.updateComplete(customerDetails);

        return getCustomerByIdOrThrow(id);
    }

    public Customer updatePartial(Long id, String name, Integer age) {
        getCustomerByIdOrThrow(id);

        if (name != null) {
            if (name.trim().length() < 3) {
                throw new IllegalArgumentException("El nom parcial ha de tenir minim 3 caràcters.");
            }
        }

        repository.updatePartial(id, name, age);
        return getCustomerByIdOrThrow(id);
    }

    public String deleteById(Long id) {
        getCustomerByIdOrThrow(id);

        repository.deleteById(id);

        return "Customer amb ID " + id + " eliminat correctament.";
    }

    public String uploadImage(Long userId, MultipartFile imagefile) throws IOException {
        Customer customer = getCustomerByIdOrThrow(userId);

        String uploadDir = "src/main/resources/public/images/";
        Path uploadPath = Paths.get(uploadDir);

        try {
            Files.createDirectories(uploadPath);
        } catch(IOException e) {
            throw new IOException("No s'ha pogut crear el directori de càrrega: " + uploadDir);
        }

        String fileName = userId + "_profile_image.jpg";
        Path finalPath = uploadPath.resolve(fileName);

        try (var inputStream = imagefile.getInputStream()){
            Files.copy(inputStream, finalPath, StandardCopyOption.REPLACE_EXISTING);
        }catch (IOException e) {
            throw new IOException("Error en guardar el fitxer: " + fileName);
        }

        String imageUrl = "/images/" + fileName;
        repository.updateImagePath(userId, imageUrl);

        return imageUrl;
    }

    public String uploadCsv(MultipartFile csvFile) throws IOException {
        int savedCount = 0;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(csvFile.getInputStream()))) {
            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) { //saltem la capçalera
                    continue;
                }

                String[] fields = line.split(",");

                if (fields.length >= 4) {
                    try {
                        Customer customer = new Customer(
                                fields[0].trim(),
                                fields[1].trim(),
                                Integer.parseInt(fields[2].trim()),
                                fields[3].trim()
                        );

                        repository.save(customer);
                        savedCount++;
                    } catch (NumberFormatException e) {
                        System.err.println("ERROR: Línia " + lineNumber + ": Edat amb format incorrecte. Saltant registre");
                    }
                }
            }
        }

        //guardar fitxer csv original en una carpeta de backup(NIO2)

        String backupDir = "src/main/resources/csv_processed/";
        Path backupPath = Paths.get(backupDir);

        Files.createDirectories(backupPath);

        String originalFilename = csvFile.getOriginalFilename();
        Path finalBackupPath = backupPath.resolve(originalFilename);

        try (var inputStream = csvFile.getInputStream()) {
            Files.copy(inputStream, finalBackupPath, StandardCopyOption.REPLACE_EXISTING);
        }

        return "Càrrega massica completada. " + savedCount + "usuaris guardats correctament. Fitxer original guardat a: " + backupDir + originalFilename;
    }

    public String uploadJson(MultipartFile jsonFile) throws IOException {

        ObjectMapper objectMapper = new ObjectMapper();
        CustomerDataDTO dataDTO;

        try (var inputStream = jsonFile.getInputStream()) {
            dataDTO = objectMapper.readValue(inputStream, CustomerDataDTO.class);
        } catch (Exception e) {
            throw new IOException("Error en el format del fitxer JSON. Assegura't que l'estructura és correcta.", e);
        }

        List<UserJsonDTO> users = dataDTO.getData().getUsers();
        int savedCount = 0;

        for (UserJsonDTO userDto : users) {
            try {
                Customer customer = new Customer(
                        userDto.getName(),
                        userDto.getDescription(),
                        30,
                        "JSON Load"
                );

                repository.save(customer);
                savedCount++;

            } catch (Exception e) {
                System.err.println("ERROR en guardar l'usuari " + userDto.getName() + ": " + e.getMessage());
            }
        }

        String backupDir = "src/main/resources/json_processed/";
        Path backupPath = Paths.get(backupDir);

        Files.createDirectories(backupPath);

        String originalFilename = jsonFile.getOriginalFilename();
        Path finalBackupPath = backupPath.resolve(originalFilename);

        try (var inputStream = jsonFile.getInputStream()) {
            Files.copy(inputStream, finalBackupPath, StandardCopyOption.REPLACE_EXISTING);
        }

        return "Càrrega massiva JSON completada. " + savedCount + " usuaris guardats correctament. Fitxer original guardat a: " + backupDir + originalFilename;
    }
}
