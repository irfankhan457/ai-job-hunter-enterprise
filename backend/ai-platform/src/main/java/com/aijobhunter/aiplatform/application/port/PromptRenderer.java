package com.aijobhunter.aiplatform.application.port;

import com.aijobhunter.aiplatform.domain.PromptTemplate;
import java.util.Map;

public interface PromptRenderer {

    /** Renders {{variable}} placeholders from the template. */
    String render(PromptTemplate template, Map<String, String> variables);

    String render(String template, Map<String, String> variables);
}
