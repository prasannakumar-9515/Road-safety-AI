package com.example.demo.service;

import com.example.demo.entity.Authority;
import java.util.List;

public interface AuthorityService {
    Authority create(Authority entity);
    Authority getById(Long id);
    List<Authority> getAll();
    Authority update(Long id, Authority entity);
    void delete(Long id);
}
