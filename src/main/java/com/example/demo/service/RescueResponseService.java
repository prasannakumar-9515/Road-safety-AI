package com.example.demo.service;

import com.example.demo.entity.RescueResponse;
import java.util.List;

public interface RescueResponseService {
    RescueResponse create(RescueResponse entity);
    RescueResponse getById(Long id);
    List<RescueResponse> getAll();
    RescueResponse update(Long id, RescueResponse entity);
    void delete(Long id);
}
