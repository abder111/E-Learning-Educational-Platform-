package com.example.platform.ai;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class AgentIA {

        private final GroqClient groqClient;
        private final RAGEngine ragEngine;

        public AgentIA(GroqClient groqClient, RAGEngine ragEngine) {
                this.groqClient = groqClient;
                this.ragEngine = ragEngine;
        }

        public String generateQuiz(Long courseId, String topic, String difficulty, int numberOfQuestions) {
                // 1. Retrieve Context via RAG
                List<String> contextChunks = ragEngine.retrieve(courseId, topic, 3);
                String context = String.join("\n", contextChunks);

                // 2. Construct Prompt
                String systemPrompt = """
                                You are an expert educational AI. Your goal is to generate a quiz based strictly on the provided context.

                                CRITICAL: Output MUST be a raw JSON array of objects.
                                - Do NOT include markdown code blocks (```json).
                                - Do NOT include any introductory or concluding text.
                                - Do NOT include any markdown headers (e.g., # Quiz).
                                - ONLY output the raw JSON array starting with [ and ending with ].

                                Question Types supported:
                                1. MULTIPLE_CHOICE
                                2. TRUE_FALSE

                                Each object must have:
                                - "type" (one of the above strings)
                                - "statement" (string)
                                - "choices" (array of strings)
                                - "correctIndex" (int, 0-based)
                                - "explanation" (string, validation for the student)

                                Output ONLY the JSON array.
                                """;

                String userPrompt = String.format("""
                                Context:
                                %s

                                Task: Generate %d questions about "%s".
                                Mix: 80%% Multiple Choice, 20%% True/False.
                                Difficulty: %s.

                                JSON Output:
                                """, context, numberOfQuestions, topic, difficulty);

                // 3. Call LLM
                return groqClient.chat(systemPrompt, userPrompt);
        }

        public String evaluateAnswer(String question, String studentAnswer, String criteria) {
                String systemPrompt = """
                                You are a strict academic grader. Evaluate the student's answer based on the criteria.
                                Output JSON: { "correct": boolean, "feedback": string }
                                """;

                String userPrompt = String.format("""
                                Question: %s
                                Student Answer: %s
                                Grading Criteria: %s
                                """, question, studentAnswer, criteria);

                return groqClient.chat(systemPrompt, userPrompt);
        }

        public String generateFlashcards(String topic, String content, int count) {
                String systemPrompt = """
                                You are a study aid generator. Create flashcards based on the provided content.
                                Output ONLY a raw JSON Array of objects. Example: [{"term": "Term1", "definition": "Def1"}, {"term": "Term2", "definition": "Def2"}]
                                Do not include markdown formatting (like ```json). Do not include introductory text.
                                Keep definitions concise (under 30 words).
                                """;

                // Truncate content if too long to avoid context window issues (approx 2000
                // chars)
                String safeContent = content.length() > 2000 ? content.substring(0, 2000) + "..." : content;

                String userPrompt = String.format("Generate %d flashcards about: %s\n\nContent:\n%s", count, topic,
                                safeContent);
                return groqClient.chat(systemPrompt, userPrompt);
        }

        public String generateRoadmap(String topic) {
                String systemPrompt = """
                                You are a senior curriculum architect. Create a professional learning roadmap using Mermaid.js flowchart syntax.

                                STRICT RULES - FOLLOW EXACTLY:
                                1. Start with exactly: graph TD
                                2. Use simple node IDs like A, B, C, D, E, F, G, H.
                                3. Use square brackets for labels: A[Label Text]
                                4. NEVER use parentheses ( ) in labels. NEVER use colons : in labels. NEVER use quotes inside labels. NEVER use ampersand & in labels. NEVER use semicolons ; in labels.
                                5. Use simple arrows: A --> B or A -->|edge label| B
                                6. Edge labels must also NOT contain parentheses, colons, quotes, or special characters.
                                7. Do NOT use subgraphs.
                                8. Do NOT wrap output in markdown code blocks.
                                9. Do NOT add any text before or after the Mermaid code.
                                10. Keep labels short - maximum 5 words per label.
                                11. Include 6-8 nodes.

                                EXAMPLE OUTPUT FORMAT:
                                graph TD
                                A[Introduction and Basics] --> B[Core Concepts]
                                B --> C[Intermediate Skills]
                                C --> D[Advanced Topics]
                                D --> E[Real World Projects]
                                E --> F[Mastery and Review]
                                """;

                String userPrompt = String.format(
                                "Design a comprehensive learning roadmap for: %s. Include at least 6-8 key milestones.",
                                topic);
                return groqClient.chat(systemPrompt, userPrompt);
        }
}
