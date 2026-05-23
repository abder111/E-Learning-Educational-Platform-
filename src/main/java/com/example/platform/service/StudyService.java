package com.example.platform.service;

import com.example.platform.ai.AgentIA;
import com.example.platform.model.Course;
import com.example.platform.model.Flashcard;
import com.example.platform.repository.CourseRepository;
import com.example.platform.repository.FlashcardRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class StudyService {

    private final CourseRepository courseRepository;
    private final FlashcardRepository flashcardRepository;
    private final AgentIA agentIA;
    private final ObjectMapper objectMapper;

    public StudyService(CourseRepository courseRepository, FlashcardRepository flashcardRepository, AgentIA agentIA,
            ObjectMapper objectMapper) {
        this.courseRepository = courseRepository;
        this.flashcardRepository = flashcardRepository;
        this.agentIA = agentIA;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<Flashcard> getOrCreateFlashcards(Long courseId) {
        // Check if existing
        List<Flashcard> existing = flashcardRepository.findByCourseId(courseId);
        if (!existing.isEmpty()) {
            return existing;
        }

        // Generate
        Course course = courseRepository.findById(courseId).orElseThrow();
        // Pass content, defaulting to title if content is empty
        String content = (course.getContent() != null && !course.getContent().isEmpty()) ? course.getContent()
                : course.getTitle();

        System.out.println("DEBUG: Generating flashcards for course: " + course.getTitle());
        System.out.println("DEBUG: Content length: " + content.length());

        try {
            String jsonResponse = agentIA.generateFlashcards(course.getTitle(), content, 5);
            System.out.println("DEBUG: Raw AI Response: " + jsonResponse);

            // Robust JSON extraction
            int startIndex = jsonResponse.indexOf("[");
            int endIndex = jsonResponse.lastIndexOf("]");

            if (startIndex >= 0 && endIndex > startIndex) {
                jsonResponse = jsonResponse.substring(startIndex, endIndex + 1);
            } else {
                System.err
                        .println("ERROR: No JSON array found in response. Start: " + startIndex + ", End: " + endIndex);
                return Collections.emptyList();
            }

            System.out.println("DEBUG: Extracted JSON: " + jsonResponse);

            List<Map<String, String>> cardsData = objectMapper.readValue(jsonResponse, new TypeReference<>() {
            });

            System.out.println("DEBUG: Parsed " + cardsData.size() + " cards.");

            for (Map<String, String> data : cardsData) {
                Flashcard f = new Flashcard();
                f.setTerm(data.get("term"));
                f.setDefinition(data.get("definition"));
                f.setCourse(course);
                flashcardRepository.save(f);
            }
            return flashcardRepository.findByCourseId(courseId);

        } catch (Exception e) {
            System.err.println("ERROR: Flashcard generation failed: " + e.getMessage());
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Transactional
    public String getOrCreateRoadmap(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        if (course.getRoadmapMarkdown() != null && !course.getRoadmapMarkdown().isEmpty()) {
            return course.getRoadmapMarkdown();
        }

        try {
            // Generate
            String mermaidCode = agentIA.generateRoadmap(course.getTitle());
            System.out.println("DEBUG: Raw roadmap AI response: " + mermaidCode);

            // Sanitize the Mermaid code
            mermaidCode = sanitizeMermaidCode(mermaidCode);
            System.out.println("DEBUG: Sanitized roadmap: " + mermaidCode);

            course.setRoadmapMarkdown(mermaidCode);
            courseRepository.save(course);
            return course.getRoadmapMarkdown();
        } catch (Exception e) {
            System.err.println("ERROR: Roadmap generation failed: " + e.getMessage());
            e.printStackTrace();
            // Return a safe fallback roadmap
            String fallback = "graph TD\nA[Start Learning] --> B[Core Concepts]\nB --> C[Practice Exercises]\nC --> D[Advanced Topics]\nD --> E[Final Review]\nE --> F[Mastery]";
            course.setRoadmapMarkdown(fallback);
            courseRepository.save(course);
            return fallback;
        }
    }

    private String sanitizeMermaidCode(String code) {
        if (code == null || code.isBlank()) {
            return "graph TD\nA[Start] --> B[End]";
        }

        // Step 1: Remove markdown code fences (various formats)
        code = code.replaceAll("(?s)```mermaid\\s*", "");
        code = code.replaceAll("(?s)```\\s*$", "");
        code = code.replaceAll("(?m)^```\\s*", "");
        code = code.trim();

        // Step 2: Remove any leading text before 'graph'
        int graphIndex = code.indexOf("graph");
        if (graphIndex > 0) {
            code = code.substring(graphIndex);
        } else if (graphIndex < 0) {
            // No 'graph' keyword found, prepend it
            code = "graph TD\n" + code;
        }

        // Step 3: Remove style/classDef directives (Mermaid v11 can be strict)
        code = code.replaceAll("(?m)^\\s*style\\s+.*$", "");
        code = code.replaceAll("(?m)^\\s*classDef\\s+.*$", "");
        code = code.replaceAll("(?m)^\\s*class\\s+\\w.*$", "");

        // Step 4: Sanitize content inside square bracket labels [...] and edge labels |...|
        StringBuilder result = new StringBuilder();
        boolean insideBracket = false;
        boolean insideEdgeLabel = false;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (!insideEdgeLabel && c == '[') {
                insideBracket = true;
                result.append(c);
            } else if (insideBracket && c == ']') {
                insideBracket = false;
                result.append(c);
            } else if (!insideBracket && c == '|') {
                // Toggle edge label mode
                insideEdgeLabel = !insideEdgeLabel;
                result.append(c);
            } else if (insideBracket || insideEdgeLabel) {
                // Remove characters that break Mermaid inside labels
                if (c == '(' || c == ')' || c == ':' || c == ';' || c == '"'
                        || c == '\'' || c == '&' || c == '#' || c == '`'
                        || c == '{' || c == '}' || c == '<' || c == '>') {
                    result.append(' '); // replace with space
                } else {
                    result.append(c);
                }
            } else {
                result.append(c);
            }
        }

        // Step 5: Remove trailing semicolons on lines (graph TD; -> graph TD)
        String sanitized = result.toString();
        sanitized = sanitized.replaceAll(";\\s*$", "");
        sanitized = sanitized.replaceAll(";\\s*\\n", "\n");

        // Step 6: Collapse multiple spaces inside labels
        sanitized = sanitized.replaceAll("\\[\\s+", "[");
        sanitized = sanitized.replaceAll("\\s+\\]", "]");
        sanitized = sanitized.replaceAll("  +", " ");

        // Step 7: Remove empty lines
        sanitized = sanitized.replaceAll("(?m)^\\s*\\n", "");

        // Step 8: Final validation - ensure we have at least one arrow
        if (!sanitized.contains("-->")) {
            return "graph TD\nA[Start Learning] --> B[Core Concepts]\nB --> C[Practice]\nC --> D[Advanced Topics]\nD --> E[Mastery]";
        }

        return sanitized.trim();
    }

    @Transactional
    public void deleteDeck(Long courseId) {
        flashcardRepository.deleteByCourseId(courseId);
    }

    @Transactional
    public List<Flashcard> regenerateDeck(Long courseId) {
        deleteDeck(courseId);
        // getOrCreateFlashcards will generate new ones since list is empty
        return getOrCreateFlashcards(courseId);
    }

    @Transactional
    public void regenerateRoadmap(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        course.setRoadmapMarkdown(null);
        courseRepository.save(course);
        getOrCreateRoadmap(courseId);
    }

    @Transactional
    public List<Flashcard> addMoreCards(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        String content = (course.getContent() != null && !course.getContent().isEmpty()) ? course.getContent()
                : course.getTitle();

        try {
            String jsonResponse = agentIA.generateFlashcards(course.getTitle(), content, 5);
            int startIndex = jsonResponse.indexOf("[");
            int endIndex = jsonResponse.lastIndexOf("]");

            if (startIndex >= 0 && endIndex > startIndex) {
                jsonResponse = jsonResponse.substring(startIndex, endIndex + 1);
            } else {
                return flashcardRepository.findByCourseId(courseId);
            }

            List<Map<String, String>> cardsData = objectMapper.readValue(jsonResponse, new TypeReference<>() {
            });

            for (Map<String, String> data : cardsData) {
                Flashcard f = new Flashcard();
                f.setTerm(data.get("term"));
                f.setDefinition(data.get("definition"));
                f.setCourse(course);
                flashcardRepository.save(f);
            }
        } catch (Exception e) {
            System.err.println("ERROR: Adding more flashcards failed: " + e.getMessage());
        }
        return flashcardRepository.findByCourseId(courseId);
    }
}
