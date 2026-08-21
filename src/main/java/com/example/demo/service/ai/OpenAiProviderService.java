package com.example.demo.service.ai;

import com.example.demo.dto.AiAnalysisResult;
import com.example.demo.exception.AiAnalysisException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.File;
import java.util.*;

@Service
public class OpenAiProviderService implements AiProviderService {

    private static final Logger log = LoggerFactory.getLogger(OpenAiProviderService.class);

    private final WebClient openAiWebClient;
    private final AiPromptService promptService;
    private final ObjectMapper objectMapper;

    @Value("${openai.model:gpt-4o}")
    private String model;

    @Value("${openai.audio.model:whisper-1}")
    private String audioModel;

    @Value("${openai.max-tokens:4096}")
    private int maxTokens;

    @Value("${openai.temperature:0.2}")
    private double temperature;

    public OpenAiProviderService(WebClient openAiWebClient,
            AiPromptService promptService,
            ObjectMapper objectMapper) {
        this.openAiWebClient = openAiWebClient;
        this.promptService = promptService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiAnalysisResult analyzeImage(String imageUrl, String emergencyContext) {
        return analyzeImages(List.of(imageUrl), emergencyContext);
    }

    @Override
    public AiAnalysisResult analyzeImages(List<String> imageUrls, String emergencyContext) {
        log.info("AI analysis started: {} image(s)", imageUrls.size());
        long start = System.currentTimeMillis();

        List<Map<String, Object>> contentParts = new ArrayList<>();

        // Text prompt part
        contentParts.add(Map.of("type", "text",
                "text", promptService.buildImageAnalysisPrompt(emergencyContext)));

        // Image URL parts
        for (String url : imageUrls) {
            contentParts.add(Map.of(
                    "type", "image_url",
                    "image_url", Map.of("url", url, "detail", "high")));
        }

        String responseJson = callChatCompletion(contentParts);
        AiAnalysisResult result = parseAiResponse(responseJson);
        result.setModelName(model);
        result.setProcessingTimeMs(System.currentTimeMillis() - start);

        log.info("AI analysis completed in {}ms", result.getProcessingTimeMs());
        return result;
    }

    @Override
    public String transcribeAudio(File audioFile) {
        log.info("Audio transcription started: {}", audioFile.getName());

        try {
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("file", new FileSystemResource(audioFile));
            builder.part("model", audioModel);
            builder.part("response_format", "text");

            String transcript = openAiWebClient.post()
                    .uri("/audio/transcriptions")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Audio transcription completed, length: {} chars",
                    transcript != null ? transcript.length() : 0);
            return transcript;

        } catch (WebClientResponseException e) {
            log.error("OpenAI audio transcription failed: {} {}", e.getStatusCode(), e.getStatusText());
            throw new AiAnalysisException("Audio transcription failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Audio transcription error", e);
            throw new AiAnalysisException("Audio transcription failed: " + e.getMessage());
        }
    }

    @Override
    public AiAnalysisResult analyzeMultimodalEvidence(
            List<String> imageUrls,
            List<AiAnalysisResult> frameAnalyses,
            String voiceTranscript,
            String emergencyContext) {

        log.info("Multimodal analysis started: images={}, videoFrameAnalyses={}, hasTranscript={}",
                imageUrls != null ? imageUrls.size() : 0,
                frameAnalyses != null ? frameAnalyses.size() : 0,
                voiceTranscript != null && !voiceTranscript.isBlank());

        long start = System.currentTimeMillis();

        List<Map<String, Object>> contentParts = new ArrayList<>();

        // Build multimodal prompt
        String prompt = promptService.buildMultimodalPrompt(
                imageUrls != null && !imageUrls.isEmpty(),
                frameAnalyses != null && !frameAnalyses.isEmpty(),
                voiceTranscript, emergencyContext);

        // Add video frame analysis summaries as text
        if (frameAnalyses != null && !frameAnalyses.isEmpty()) {
            StringBuilder videoSummary = new StringBuilder("\n\nVIDEO FRAME ANALYSIS RESULTS:\n");
            for (int i = 0; i < frameAnalyses.size(); i++) {
                AiAnalysisResult fa = frameAnalyses.get(i);
                videoSummary.append("Frame ").append(i + 1).append(": ")
                        .append(fa.getAiSummary()).append("\n");
            }
            prompt = prompt + videoSummary;
        }

        contentParts.add(Map.of("type", "text", "text", prompt));

        // Add images
        if (imageUrls != null) {
            for (String url : imageUrls) {
                contentParts.add(Map.of(
                        "type", "image_url",
                        "image_url", Map.of("url", url, "detail", "high")));
            }
        }

        String responseJson = callChatCompletion(contentParts);
        AiAnalysisResult result = parseAiResponse(responseJson);
        result.setModelName(model);
        result.setProcessingTimeMs(System.currentTimeMillis() - start);

        log.info("Multimodal analysis completed in {}ms", result.getProcessingTimeMs());
        return result;
    }

    @Override
    public AiAnalysisResult summarizeFrameAnalyses(List<AiAnalysisResult> frameAnalyses, String emergencyContext) {
        log.info("Summarizing {} frame analyses", frameAnalyses.size());
        long start = System.currentTimeMillis();

        StringBuilder content = new StringBuilder();
        content.append(promptService.buildFrameSummaryPrompt(frameAnalyses.size()));
        content.append("\n\n");

        for (int i = 0; i < frameAnalyses.size(); i++) {
            AiAnalysisResult fa = frameAnalyses.get(i);
            try {
                content.append("Frame ").append(i + 1).append(":\n")
                        .append(objectMapper.writeValueAsString(fa)).append("\n\n");
            } catch (JsonProcessingException e) {
                content.append("Frame ").append(i + 1).append(": ")
                        .append(fa.getAiSummary()).append("\n\n");
            }
        }

        List<Map<String, Object>> contentParts = List.of(
                Map.of("type", "text", "text", content.toString()));

        String responseJson = callChatCompletion(contentParts);
        AiAnalysisResult result = parseAiResponse(responseJson);
        result.setModelName(model);
        result.setProcessingTimeMs(System.currentTimeMillis() - start);
        return result;
    }

    // ========== Internal Methods ==========

    private String callChatCompletion(List<Map<String, Object>> contentParts) {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", model);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        List<Map<String, Object>> messages = List.of(
                Map.of("role", "system", "content", promptService.getSystemPrompt()),
                Map.of("role", "user", "content", contentParts));
        requestBody.put("messages", messages);

        try {
            String requestJson = objectMapper.writeValueAsString(requestBody);

            String responseBody = openAiWebClient.post()
                    .uri("/chat/completions")
                    .bodyValue(requestJson)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // Extract the content from OpenAI response
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");
            if (choices.isEmpty()) {
                throw new AiAnalysisException("OpenAI returned empty choices");
            }

            String content = choices.get(0).path("message").path("content").asText();

            // Strip markdown code fences if present
            if (content.startsWith("```")) {
                content = content.replaceAll("^```(?:json)?\\s*", "").replaceAll("\\s*```$", "");
            }

            return content.trim();

        } catch (WebClientResponseException e) {
            log.error("OpenAI API error: {} {}", e.getStatusCode(), e.getStatusText());
            throw new AiAnalysisException("OpenAI API call failed: " + e.getMessage());
        } catch (AiAnalysisException e) {
            throw e;
        } catch (Exception e) {
            log.error("OpenAI request failed", e);
            throw new AiAnalysisException("OpenAI request failed: " + e.getMessage());
        }
    }

    private AiAnalysisResult parseAiResponse(String json) {
        try {
            return objectMapper.readValue(json, AiAnalysisResult.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse AI response JSON: {}", json);
            throw new AiAnalysisException("Failed to parse AI response: " + e.getMessage());
        }
    }
}
