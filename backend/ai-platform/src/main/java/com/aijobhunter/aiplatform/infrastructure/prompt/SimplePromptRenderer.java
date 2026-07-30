package com.aijobhunter.aiplatform.infrastructure.prompt;

import com.aijobhunter.aiplatform.application.port.PromptRenderer;
import com.aijobhunter.aiplatform.domain.PromptTemplate;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class SimplePromptRenderer implements PromptRenderer {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{\\s*([a-zA-Z0-9_.-]+)\\s*}}");

    @Override
    public String render(PromptTemplate template, Map<String, String> variables) {
        return render(template.template(), variables);
    }

    @Override
    public String render(String template, Map<String, String> variables) {
        if (template == null) {
            return "";
        }
        Map<String, String> vars = variables == null ? Map.of() : variables;
        Matcher m = PLACEHOLDER.matcher(template);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String key = m.group(1);
            // Treat all template variables as untrusted user/document content
            String val = PromptSafety.sanitizeUntrusted(vars.getOrDefault(key, ""));
            m.appendReplacement(sb, Matcher.quoteReplacement(val));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
