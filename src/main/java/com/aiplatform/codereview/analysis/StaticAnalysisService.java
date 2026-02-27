package com.aiplatform.codereview.analysis;

import com.aiplatform.codereview.domain.IssueSeverity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class StaticAnalysisService {

    private static final Pattern METHOD_PATTERN = Pattern.compile("(public|private|protected)\\s+[\\w<>\\[\\]]+\\s+\\w+\\s*\\([^)]*\\)\\s*\\{");
    private static final Pattern STRING_LITERAL_PATTERN = Pattern.compile("\"[^\"]{10,}\"");

    public List<DetectedIssue> analyzeJava(String code) {
        List<DetectedIssue> issues = new ArrayList<>();

        int methodCount = 0;
        int braceDepth = 0;
        int maxDepth = 0;
        int longestMethodLines = 0;
        int currentMethodLines = 0;
        boolean inMethod = false;
        int classLineCount = 0;

        String[] lines = code.split("\\R");
        for (String line : lines) {
            String trimmed = line.trim();
            classLineCount++;
            if (METHOD_PATTERN.matcher(trimmed).find()) {
                methodCount++;
                inMethod = true;
                currentMethodLines = 0;
                braceDepth = 1;
                maxDepth = Math.max(maxDepth, braceDepth);
                continue;
            }

            if (inMethod) {
                currentMethodLines++;
                for (char c : line.toCharArray()) {
                    if (c == '{') {
                        braceDepth++;
                        maxDepth = Math.max(maxDepth, braceDepth);
                    } else if (c == '}') {
                        braceDepth--;
                    }
                }
                if (braceDepth <= 0) {
                    inMethod = false;
                    longestMethodLines = Math.max(longestMethodLines, currentMethodLines);
                }
            }
        }

        if (longestMethodLines > 60) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.MEDIUM,
                    "Long Method",
                    "Detected method longer than 60 lines.",
                    "Split method into smaller private methods and extract cohesive responsibilities.",
                    null
            ));
        }

        if (maxDepth > 4) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.MEDIUM,
                    "Nested Complexity",
                    "Detected deeply nested blocks; estimated nesting depth above 4.",
                    "Use guard clauses, strategy extraction, or early returns to reduce nesting.",
                    null
            ));
        }

        if (classLineCount > 500 || methodCount > 25) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.MEDIUM,
                    "Large Class",
                    "Class appears to be too large by line count or method count.",
                    "Split this class by business capability and avoid God-object design.",
                    null
            ));
        }

        if (!code.contains("Objects.requireNonNull")
                && (code.contains("@Autowired") || code.contains("new ") || code.contains("return"))) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.LOW,
                    "Null Safety",
                    "Potential missing null checks in paths with object usage.",
                    "Validate nullable inputs explicitly with Objects.requireNonNull or argument validation.",
                    null
            ));
        }

        Matcher literalMatcher = STRING_LITERAL_PATTERN.matcher(code);
        int hardcodedStrings = 0;
        while (literalMatcher.find()) {
            hardcodedStrings++;
        }
        if (hardcodedStrings > 12) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.LOW,
                    "Hardcoded Strings",
                    "Many hardcoded strings detected.",
                    "Extract repeated text to constants, message bundles, or configuration.",
                    null
            ));
        }

        if (code.contains("catch (Exception") && !code.contains("throw")) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.HIGH,
                    "Exception Handling",
                    "Generic exception catch may swallow failures without rethrowing.",
                    "Catch specific exceptions and preserve root cause with context.",
                    null
            ));
        }

        analyzeJavaSpecificRisks(code, issues);
        return issues;
    }

    private void analyzeJavaSpecificRisks(String code, List<DetectedIssue> issues) {
        if (code.contains("findAll(") && code.contains("for (") && code.contains("get")) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.MEDIUM,
                    "N+1 Query Risk",
                    "Potential N+1 query pattern detected with iteration over loaded entities.",
                    "Use fetch joins, entity graphs, batching, or dedicated projection queries.",
                    null
            ));
        }

        if (code.contains("@Service") && code.contains("Repository") && !code.contains("@Transactional")) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.MEDIUM,
                    "Transaction Boundary",
                    "Service interacting with repositories without explicit @Transactional boundary.",
                    "Add @Transactional for write operations and readOnly=true for read-only flows.",
                    null
            ));
        }

        if (code.contains("equals(") && !code.contains("hashCode(")) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.MEDIUM,
                    "equals/hashCode Contract",
                    "equals appears implemented without matching hashCode implementation.",
                    "Implement hashCode consistent with equals.",
                    null
            ));
        }

        if (code.contains(".stream()") && code.contains(".collect(Collectors.toList())")) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.LOW,
                    "Stream Efficiency",
                    "Legacy collect(Collectors.toList()) usage detected.",
                    "In Java 16+, prefer stream().toList() unless mutability is required.",
                    null
            ));
        }

        if (code.contains("static final List") && code.contains("new ArrayList")) {
            issues.add(new DetectedIssue(
                    "STATIC",
                    IssueSeverity.HIGH,
                    "Memory Leak Risk",
                    "Potential unbounded static collection retained for process lifetime.",
                    "Use bounded caches or clear references to avoid long-lived heap growth.",
                    null
            ));
        }
    }
}
