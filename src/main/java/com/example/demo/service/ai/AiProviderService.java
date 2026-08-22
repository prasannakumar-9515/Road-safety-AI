package com.example.demo.service.ai;

import com.example.demo.dto.AiAnalysisResult;

import java.io.File;
import java.util.List;

/**
 * Provider-independent interface for AI analysis operations.
 * Implementations can use OpenAI, Google Gemini, or any other AI provider.
 */
public interface AiProviderService {

    /**
     * Analyze a single image from its URL.
     */
    AiAnalysisResult analyzeImage(String imageUrl, String emergencyContext);

    /**
     * Analyze multiple images from their URLs.
     */
    AiAnalysisResult analyzeImages(List<String> imageUrls, String emergencyContext);

    /**
     * Transcribe an audio file to text using speech-to-text.
     */
    String transcribeAudio(File audioFile);

    /**
     * Analyze combined multimodal evidence: images, video frame analyses, and
     * transcript.
     */
    AiAnalysisResult analyzeMultimodalEvidence(
            List<String> imageUrls,
            List<AiAnalysisResult> frameAnalyses,
            String voiceTranscript,
            String emergencyContext);

    /**
     * Summarize multiple frame-level analyses into a single video-level assessment.
     */
    AiAnalysisResult summarizeFrameAnalyses(List<AiAnalysisResult> frameAnalyses, String emergencyContext);
}
