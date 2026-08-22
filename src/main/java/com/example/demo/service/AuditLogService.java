package com.example.demo.service;

import com.example.demo.entity.AuditLog;
import java.util.List;

public interface AuditLogService {
    AuditLog create(AuditLog entity);
    AuditLog getById(Long id);
    List<AuditLog> getAll();
    AuditLog update(Long id, AuditLog entity);
    void delete(Long id);
}
