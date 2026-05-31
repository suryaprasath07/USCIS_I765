package org.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.example.model.ClassificationResponse;
import org.example.model.ExtractInfoResponse;
import org.example.model.PremiumInfoResponse;
import org.example.prompt.ClassificationPrompt;
import org.example.prompt.ExtractInfoPrompt;
import org.example.prompt.PremiumPrompt;
import org.example.service.llm.LlmClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LlmService {
    private LlmClient llm;
    private static final Logger log = LoggerFactory.getLogger(LlmService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean isApplicationInfo(String input){
        try {
            String prompt = ClassificationPrompt.getPrompt() + "\n\nInput:\n" + input;

            String response = llm.generate(prompt);

            log.info("Classification result: {}", response);

            ClassificationResponse result =
                    objectMapper.readValue(response, ClassificationResponse.class);

            return "YES".equalsIgnoreCase(result.getMatch());

        } catch (Exception e) {
            log.error("Classification failed", e);
            return false;
        }
    }

    public ExtractInfoResponse extractInformation(String input){
        try {
            String prompt = ExtractInfoPrompt.getPrompt() + "\n\nInput:\n" + input;

            String response = llm.generate(prompt);

            log.info("Extract response: {}", response);

            return objectMapper.readValue(response, ExtractInfoResponse.class);

        } catch (Exception e) {
            log.error("Extraction failed", e);
            return null;
        }
    }

    public PremiumInfoResponse extractPremiumInformation(String input){
        try {
            String prompt = PremiumPrompt.getPrompt() + "\n\nInput:\n" + input;

            String response = llm.generate(prompt);

            log.info("Premium response: {}", response);

            return objectMapper.readValue(response, PremiumInfoResponse.class);

        } catch (Exception e) {
            log.error("Premium extraction failed", e);
            return null;
        }
    }

}
