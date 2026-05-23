package com.example.platform.ai;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class RAGEngine {

    private final GroqClient groqClient;
    // Simple in-memory storage: CourseId -> List of Chunks
    private final Map<Long, List<VectorChunk>> vectorStore = new HashMap<>();

    public RAGEngine(GroqClient groqClient) {
        this.groqClient = groqClient;
    }

    public void ingest(Long courseId, String content) {
        // 1. Chunking
        List<String> chunks = splitIntoChunks(content, 500);

        // 2. Embedding & Storage
        List<VectorChunk> vectorChunks = new ArrayList<>();
        for (String text : chunks) {
            List<Double> embedding = groqClient.embed(text);
            vectorChunks.add(new VectorChunk(text, embedding));
        }

        vectorStore.put(courseId, vectorChunks);
    }

    public void addDocument(Long courseId, String content) {
        List<String> chunks = splitIntoChunks(content, 500);
        List<VectorChunk> newChunks = new ArrayList<>();
        for (String text : chunks) {
            List<Double> embedding = groqClient.embed(text);
            newChunks.add(new VectorChunk(text, embedding));
        }

        vectorStore.computeIfAbsent(courseId, k -> new ArrayList<>()).addAll(newChunks);
    }

    public List<String> retrieve(Long courseId, String query, int topK) {
        List<VectorChunk> courseChunks = vectorStore.get(courseId);
        if (courseChunks == null || courseChunks.isEmpty()) {
            return Collections.emptyList();
        }

        // Embed query
        List<Double> queryEmbedding = groqClient.embed(query);

        // Compute similarities
        return courseChunks.stream()
                .map(chunk -> new AbstractMap.SimpleEntry<>(chunk, cosineSimilarity(queryEmbedding, chunk.embedding)))
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue())) // Descending
                .limit(topK)
                .map(e -> e.getKey().text)
                .collect(Collectors.toList());
    }

    private List<String> splitIntoChunks(String text, int maxSize) {
        List<String> chunks = new ArrayList<>();
        // Split by double newline to preserve paragraphs
        String[] paragraphs = text.split("\\n\\n");
        StringBuilder currentChunk = new StringBuilder();

        for (String paragraph : paragraphs) {
            if (currentChunk.length() + paragraph.length() + 2 > maxSize) {
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                    currentChunk.setLength(0);
                }
                // If a single paragraph is too huge, we might still split it (fallback)
                if (paragraph.length() > maxSize) {
                    // Naive split for massive paragraphs
                    int len = paragraph.length();
                    for (int i = 0; i < len; i += maxSize) {
                        chunks.add(paragraph.substring(i, Math.min(len, i + maxSize)));
                    }
                } else {
                    currentChunk.append(paragraph);
                }
            } else {
                if (currentChunk.length() > 0) {
                    currentChunk.append("\n\n");
                }
                currentChunk.append(paragraph);
            }
        }

        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
    }

    private double cosineSimilarity(List<Double> v1, List<Double> v2) {
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < v1.size(); i++) {
            dotProduct += v1.get(i) * v2.get(i);
            normA += Math.pow(v1.get(i), 2);
            normB += Math.pow(v2.get(i), 2);
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private static class VectorChunk {
        String text;
        List<Double> embedding;

        public VectorChunk(String text, List<Double> embedding) {
            this.text = text;
            this.embedding = embedding;
        }
    }
}
