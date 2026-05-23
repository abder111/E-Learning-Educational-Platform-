package com.example.platform.service;

import com.example.platform.ai.GroqClient;
import com.example.platform.ai.RAGEngine;
import com.example.platform.model.Course;
import com.example.platform.model.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AIChatService {

    private final RAGEngine ragEngine;
    private final GroqClient groqClient;
    private final CourseService courseService;

    public AIChatService(RAGEngine ragEngine, GroqClient groqClient, CourseService courseService) {
        this.ragEngine = ragEngine;
        this.groqClient = groqClient;
        this.courseService = courseService;
    }

    public String askQuestion(Long courseId, String question, User user) {
        // 1. Validate course access (handled by controller security usually, but good
        // to be safe)
        Course course = courseService.getCourseById(courseId);

        // 2. Retrieve context from RAG
        // Retrieve top 3 chunks for context
        List<String> contextChunks = ragEngine.retrieve(courseId, question, 3);
        String context = String.join("\n\n", contextChunks);

        // 3. Construct the prompt
        String systematicPrompt = String.format(
                """
                        You are an expert AI tutor for the course "%s".
                        Your goal is to help the student understand the material.

                        Use the following context from the course to answer the student's question.
                        If the answer is not in the context, use your general knowledge but mention that it might not be covered in the course.

                        CRITICAL INSTRUCTIONS:
                        1. Format your response using proper Markdown (bold, lists, etc., where appropriate).
                        2. Your entire response MUST NOT exceed 5 lines of text. Be extremely concise.
                        3. Focus on being encouraging and easy to understand.

                        Context:
                        %s

                        Student Question: %s
                        """,
                course.getTitle(), context, question);

        // 4. Call Ollama
        // We'll use the generate method. Assuming it returns a String or we might need
        // to parse JSON if strictly structured.
        // For now, simple text generation.
        return groqClient.generate(systematicPrompt);
    }
}
