package com.example.demo.service.serviceimpl;

import com.example.demo.entity.QrCode;
import com.example.demo.repository.QrCodeRepository;
import com.example.demo.service.QrCodeService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QrCodeServiceImpl implements QrCodeService {

    QrCodeRepository repository;

    @Override
    public QrCode create(QrCode entity) {
        return repository.save(entity);
    }

    @Override
    public QrCode getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("QrCode not found: " + id));
    }

    @Override
    public List<QrCode> getAll() {
        return repository.findAll();
    }

    @Override
    public QrCode update(Long id, QrCode entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("QrCode not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("QrCode not found: " + id);
        }
        repository.deleteById(id);
    }
}
