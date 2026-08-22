package com.example.demo.service;

import com.example.demo.entity.NearbyService;
import java.util.List;

public interface NearbyServiceService {
    NearbyService create(NearbyService entity);
    NearbyService getById(Long id);
    List<NearbyService> getAll();
    NearbyService update(Long id, NearbyService entity);
    void delete(Long id);
}
