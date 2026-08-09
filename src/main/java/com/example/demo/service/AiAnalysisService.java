package com.example.demo.service;

import com.example.demo.entity.AiAnalysis;
import java.util.List;

public interface AiAnalysisService {
    AiAnalysis create(AiAnalysis entity);
    AiAnalysis getById(Long id);
    List<AiAnalysis> getAll();
    AiAnalysis update(Long id, AiAnalysis entity);
    void delete(Long id);
}
