package com.example.demo.service.ai;

import com.example.demo.exception.AiAnalysisException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Handles audio/voice evidence processing.
 * Downloads audio from Cloudinary URL, delegates to AI provider for
 * transcription.
 * Temporary files are always cleaned up.
 */
@Service
public class AudioProcessingService {

    private static final Logger log = LoggerFactory.getLogger(AudioProcessingService.class);

    private final AiProviderService aiProviderService;

    public AudioProcessingService(AiProviderService aiProviderService) {
        this.aiProviderService = aiProviderService;
    }

    /**
     * Download audio from Cloudinary URL and transcribe using AI provider.
     *
     * @param audioUrl Cloudinary secure URL for audio/voice file
     * @return transcribed text
     */
    public String transcribeFromUrl(String audioUrl) {
        File audioFile = null;

        try {
            // Create temp file with appropriate extension
            String extension = guessExtension(audioUrl);
            Path tempFile = Files.createTempFile("rsga-audio-", extension);
            audioFile = tempFile.toFile();

            log.info("Downloading audio for transcription");
            downloadFile(audioUrl, audioFile);

            if (!audioFile.exists() || audioFile.length() == 0) {
                throw new AiAnalysisException("Failed to download audio file");
            }

            log.info("Audio file downloaded, size: {} bytes", audioFile.length());
            String transcript = aiProviderService.transcribeAudio(audioFile);

            if (transcript == null || transcript.isBlank()) {
                log.warn("Audio transcription returned empty result");
                return "";
            }

            return transcript.trim();

        } catch (AiAnalysisException e) {
            throw e;
        } catch (Exception e) {
            log.error("Audio processing failed", e);
            throw new AiAnalysisException("Audio processing failed: " + e.getMessage());
        } finally {
            if (audioFile != null && audioFile.exists()) {
                boolean deleted = audioFile.delete();
                if (!deleted) {
                    log.warn("Failed to delete temp audio file: {}", audioFile.getAbsolutePath());
                }
            }
        }
    }

    private void downloadFile(String url, File destination) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        HttpResponse<Path> response = client.send(request,
                HttpResponse.BodyHandlers.ofFile(destination.toPath()));

        if (response.statusCode() != 200) {
            throw new AiAnalysisException(
                    "Failed to download audio file, HTTP status: " + response.statusCode());
        }
    }

    private String guessExtension(String url) {
        String lower = url.toLowerCase();
        if (lower.contains(".mp3"))
            return ".mp3";
        if (lower.contains(".wav"))
            return ".wav";
        if (lower.contains(".m4a"))
            return ".m4a";
        if (lower.contains(".ogg"))
            return ".ogg";
        if (lower.contains(".webm"))
            return ".webm";
        if (lower.contains(".flac"))
            return ".flac";
        return ".mp3"; // default
    }
}
