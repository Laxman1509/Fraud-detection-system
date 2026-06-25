package com.frauddetection.system.rules;

public record RuleResult(
        String ruleName,
        double score,
        String reason
) {

    public boolean triggered() {
        return score > 0;
    }
}
