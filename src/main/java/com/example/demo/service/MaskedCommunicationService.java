package com.example.demo.service;

import com.example.demo.entity.MaskedCommunication;
import java.util.List;

public interface MaskedCommunicationService {
    MaskedCommunication create(MaskedCommunication entity);
    MaskedCommunication getById(Long id);
    List<MaskedCommunication> getAll();
    MaskedCommunication update(Long id, MaskedCommunication entity);
    void delete(Long id);
}
