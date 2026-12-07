package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.SpinAnalysis;
import com.phorest.fruitmachine.domain.rules.PrizeRule;

import java.util.List;
import java.util.Optional;

public class PrizeEvaluator {

    private final List<PrizeRule> rules;

    public PrizeEvaluator(List<PrizeRule> rules) {
        this.rules = List.copyOf(rules);
        if (this.rules.isEmpty()) {
            throw new IllegalArgumentException("At least one prize rule must be configured");
        }
    }

    public Optional<PrizeRule> evaluate(
            List<String> slots,
            SpinAnalysis analysis,
            MachineConfiguration configuration) {
        return rules.stream()
                .filter(rule -> rule.matches(slots, analysis, configuration))
                .findFirst();
    }
}
