package com.smarthome.service;

import com.smarthome.model.entity.SemanticKnowledge;
import com.smarthome.repository.SemanticKnowledgeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SemanticKnowledgeService {

    @Autowired
    private SemanticKnowledgeRepository semanticKnowledgeRepository;

    public SemanticKnowledge createKnowledge(String category, String keyword, String query, String response, String context, String deviceType, String actionType, String intent, Double confidenceScore) {
        SemanticKnowledge knowledge = new SemanticKnowledge();
        knowledge.setCategory(category);
        knowledge.setKeyword(keyword);
        knowledge.setQuery(query);
        knowledge.setResponse(response);
        knowledge.setContext(context);
        knowledge.setDeviceType(deviceType);
        knowledge.setActionType(actionType);
        knowledge.setIntent(intent);
        knowledge.setConfidenceScore(confidenceScore);
        knowledge.setUsageCount(0);
        knowledge.setIsActive(true);
        return semanticKnowledgeRepository.save(knowledge);
    }

    public SemanticKnowledge updateKnowledge(Long id, String query, String response, String context, Double confidenceScore) {
        Optional<SemanticKnowledge> knowledgeOpt = semanticKnowledgeRepository.findById(id);
        if (knowledgeOpt.isEmpty()) {
            throw new RuntimeException("语义知识不存在");
        }

        SemanticKnowledge knowledge = knowledgeOpt.get();
        knowledge.setQuery(query);
        knowledge.setResponse(response);
        knowledge.setContext(context);
        knowledge.setConfidenceScore(confidenceScore);
        return semanticKnowledgeRepository.save(knowledge);
    }

    public SemanticKnowledge incrementUsage(Long id) {
        Optional<SemanticKnowledge> knowledgeOpt = semanticKnowledgeRepository.findById(id);
        if (knowledgeOpt.isEmpty()) {
            throw new RuntimeException("语义知识不存在");
        }

        SemanticKnowledge knowledge = knowledgeOpt.get();
        knowledge.setUsageCount(knowledge.getUsageCount() + 1);
        knowledge.setLastUsedAt(LocalDateTime.now());
        return semanticKnowledgeRepository.save(knowledge);
    }

    public SemanticKnowledge deactivateKnowledge(Long id) {
        Optional<SemanticKnowledge> knowledgeOpt = semanticKnowledgeRepository.findById(id);
        if (knowledgeOpt.isEmpty()) {
            throw new RuntimeException("语义知识不存在");
        }

        SemanticKnowledge knowledge = knowledgeOpt.get();
        knowledge.setIsActive(false);
        return semanticKnowledgeRepository.save(knowledge);
    }

    public List<SemanticKnowledge> getKnowledgeByCategory(String category) {
        return semanticKnowledgeRepository.findByCategoryOrderByUsageCountDesc(category);
    }

    public List<SemanticKnowledge> searchByKeyword(String keyword) {
        return semanticKnowledgeRepository.findByKeywordContainingIgnoreCase(keyword);
    }

    public List<SemanticKnowledge> getKnowledgeByDeviceType(String deviceType) {
        return semanticKnowledgeRepository.findByDeviceType(deviceType);
    }

    public List<SemanticKnowledge> getKnowledgeByActionType(String actionType) {
        return semanticKnowledgeRepository.findByActionType(actionType);
    }

    public List<SemanticKnowledge> getKnowledgeByIntent(String intent) {
        return semanticKnowledgeRepository.findByIntent(intent);
    }

    public List<SemanticKnowledge> getKnowledgeByDeviceTypeAndActionType(String deviceType, String actionType) {
        return semanticKnowledgeRepository.findByDeviceTypeAndActionType(deviceType, actionType);
    }

    public List<SemanticKnowledge> getKnowledgeByIntentOrderByConfidence(String intent) {
        return semanticKnowledgeRepository.findByIntentOrderByConfidenceScore(intent);
    }

    public List<SemanticKnowledge> getActiveKnowledge() {
        return semanticKnowledgeRepository.findActiveKnowledge();
    }

    public List<SemanticKnowledge> getKnowledgeByMinConfidenceScore(Double minScore) {
        return semanticKnowledgeRepository.findByMinConfidenceScore(minScore);
    }

    public Optional<SemanticKnowledge> getKnowledgeById(Long id) {
        return semanticKnowledgeRepository.findById(id);
    }

    public List<SemanticKnowledge> getAllKnowledge() {
        return semanticKnowledgeRepository.findAll();
    }

    public void deleteKnowledge(Long id) {
        semanticKnowledgeRepository.deleteById(id);
    }

    public long getActiveKnowledgeCount() {
        return semanticKnowledgeRepository.countActiveKnowledge();
    }
}
