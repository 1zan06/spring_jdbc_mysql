package com.ra2.spring_jdbc_mysql.repository;

import com.ra2.spring_jdbc_mysql.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CustomerRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String SELECT_ALL_SQL = "SELECT id, name, description, age, course, dataCreated, dataUpdated FROM customers";
    private static final String INSERT_SQL = "INSERT INTO customers (name, description, age, course) VALUES (?, ?, ?, ?)";
    private static final String UPDATE_COMPLETO_SQL = "UPDATE customers SET name=?, description=?, age=?, course=? WHERE id=?";
    private static final String UPDATE_PARCIAL_SQL = "UPDATE customers SET name=?, age=? WHERE id=?";
    private static final String DELETE_SQL = "DELETE FROM customers WHERE id=?";
    private static final String UPDATE_IMAGE_PATH_SQL = "UPDATE customers SET image_path=? WHERE id=?";



    public int populateInitialCustomers() {
        int count = 0;
        count += jdbcTemplate.update(INSERT_SQL, "Pere Roig", "Alumne A", 25, "DAM");
        count += jdbcTemplate.update(INSERT_SQL, "Marta Soler", "Alumne B", 21, "ASIX");
        return count;
    }


    public int save(Customer customer) {
        return jdbcTemplate.update(INSERT_SQL,
                customer.getName(),
                customer.getDescription(),
                customer.getAge(),
                customer.getCourse());
    }


    public List<Customer> findAll() {
        return jdbcTemplate.query(SELECT_ALL_SQL,
                new BeanPropertyRowMapper<>(Customer.class));
    }


    public Optional<Customer> findById(Long id) {
        String sql = SELECT_ALL_SQL + " WHERE id = ?";
        try {
            Customer customer = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Customer.class),
                    id);
            return Optional.ofNullable(customer);
        } catch (IncorrectResultSizeDataAccessException e) {
            return Optional.empty();
        }
    }


    public int updateComplete(Customer customer) {
        if (customer.getId() == null) {
            return 0;
        }
        return jdbcTemplate.update(UPDATE_COMPLETO_SQL,
                customer.getName(),
                customer.getDescription(),
                customer.getAge(),
                customer.getCourse(),
                customer.getId());
    }


    public int updatePartial(Long id, String name, Integer age) {
        return jdbcTemplate.update(UPDATE_PARCIAL_SQL, name, age, id);
    }


    public int deleteById(Long id) {
        return jdbcTemplate.update(DELETE_SQL, id);
    }

    public int updateImagePath(Long id, String path) {
        return jdbcTemplate.update(UPDATE_IMAGE_PATH_SQL, path, id);
    }
}