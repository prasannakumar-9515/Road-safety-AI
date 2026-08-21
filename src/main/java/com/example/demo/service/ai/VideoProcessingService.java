package com.example.demo.service.ai;

import com.example.demo.exception.AiAnalysisException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Extracts representative frames from video files using FFmpeg.
 * Downloads video from Cloudinary URL, extracts frames, returns frame file
 * paths.
 * All temporary files are cleaned up after processing.
 */
@Service
public class VideoProcessingService {

    private static final Logger log = LoggerFactory.getLogger(VideoProcessingService.class);
    private static final double[] FRAME_POSITIONS = { 0.0, 0.2, 0.4, 0.6, 0.8, 1.0 };

    /**
     * Download video from URL and extract representative frames.
     *
     * @param videoUrl Cloudinary secure URL
     * @return list of extracted frame file paths (caller must delete after use)
     */
    public List<File> extractFrames(String videoUrl) {
        Path tempDir = null;
        File videoFile = null;

        try {
            tempDir = Files.createTempDirectory("rsga-video-");
            videoFile = tempDir.resolve("video_input.mp4").toFile();

            // Download video
            log.info("Downloading video for frame extraction");
            downloadFile(videoUrl, videoFile);

            if (!videoFile.exists() || videoFile.length() == 0) {
                throw new AiAnalysisException("Failed to download video file");
            }

            // Get video duration
            double duration = getVideoDuration(videoFile);
            log.info("Video duration: {}s", duration);

            // Extract frames at key positions
            List<File> frames = new ArrayList<>();
            for (int i = 0; i < FRAME_POSITIONS.length; i++) {
                double position = FRAME_POSITIONS[i];
                double timestamp = duration * position;

                // Ensure last frame is slightly before end
                if (position >= 1.0) {
                    timestamp = Math.max(0, duration - 0.1);
                }

                File frameFile = tempDir.resolve("frame_" + i + ".jpg").toFile();

                try {
                    extractFrameAt(videoFile, frameFile, timestamp);
                    if (frameFile.exists() && frameFile.length() > 0) {
                        frames.add(frameFile);
                    }
                } catch (Exception e) {
                    log.warn("Failed to extract frame {} at {}s: {}", i, timestamp, e.getMessage());
                }
            }

            if (frames.isEmpty()) {
                throw new AiAnalysisException("No frames could be extracted from video");
            }

            log.info("Extracted {} frames from video", frames.size());
            return frames;

        } catch (AiAnalysisException e) {
            throw e;
        } catch (Exception e) {
            log.error("Video processing failed", e);
            throw new AiAnalysisException("Video processing failed: " + e.getMessage());
        } finally {
            // Clean up the video file (frames are cleaned up by caller)
            if (videoFile != null && videoFile.exists()) {
                videoFile.delete();
            }
        }
    }

    /**
     * Clean up temporary frame files and their parent directory.
     */
    public void cleanupFrames(List<File> frames) {
        if (frames == null)
            return;

        File parentDir = null;
        for (File frame : frames) {
            if (frame != null && frame.exists()) {
                if (parentDir == null) {
                    parentDir = frame.getParentFile();
                }
                frame.delete();
            }
        }
        if (parentDir != null && parentDir.exists()) {
            parentDir.delete();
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
            throw new AiAnalysisException("Failed to download file, HTTP status: " + response.statusCode());
        }
    }

    private double getVideoDuration(File videoFile) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "ffprobe",
                    "-v", "error",
                    "-show_entries", "format=duration",
                    "-of", "default=noprint_wrappers=1:nokey=1",
                    videoFile.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process process = pb.start();

            String output;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                output = reader.readLine();
            }

            process.waitFor();
            return Double.parseDouble(output.trim());

        } catch (Exception e) {
            log.warn("Could not determine video duration, using default 10s: {}", e.getMessage());
            return 10.0;
        }
    }

    private void extractFrameAt(File videoFile, File outputFile, double timestamp) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
                "ffmpeg",
                "-ss", String.valueOf(timestamp),
                "-i", videoFile.getAbsolutePath(),
                "-vframes", "1",
                "-q:v", "2",
                "-y",
                outputFile.getAbsolutePath());
        pb.redirectErrorStream(true);
        Process process = pb.start();

        // Consume output to avoid blocking
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            while (reader.readLine() != null) {
                /* consume */ }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new AiAnalysisException("FFmpeg frame extraction failed with exit code: " + exitCode);
        }
    }
}
