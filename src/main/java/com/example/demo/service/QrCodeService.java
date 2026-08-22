package com.example.demo.service;

import com.example.demo.entity.QrCode;
import java.util.List;

public interface QrCodeService {
    QrCode create(QrCode entity);
    QrCode getById(Long id);
    List<QrCode> getAll();
    QrCode update(Long id, QrCode entity);
    void delete(Long id);
}
