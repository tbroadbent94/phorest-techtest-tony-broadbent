package com.phorest.fruitmachine.configuration;

import com.phorest.fruitmachine.domain.GameEngine;
import com.phorest.fruitmachine.domain.PayoutCalculator;
import com.phorest.fruitmachine.domain.PrizeEvaluator;
import com.phorest.fruitmachine.domain.SpinAnalyser;
import com.phorest.fruitmachine.domain.SpinGenerator;
import com.phorest.fruitmachine.domain.rules.FullHouseRule;
import com.phorest.fruitmachine.domain.rules.JackpotRule;
import com.phorest.fruitmachine.domain.rules.SmallPrizeRule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.SecureRandom;
import java.util.List;
import java.util.random.RandomGenerator;

@Configuration
public class GameEngineConfiguration {

    @Bean
    public RandomGenerator randomGenerator() {
        return new SecureRandom();
    }

    @Bean
    public SpinGenerator spinGenerator(RandomGenerator randomGenerator) {
        return new SpinGenerator(randomGenerator);
    }

    @Bean
    public SpinAnalyser spinAnalyser() {
        return new SpinAnalyser();
    }

    @Bean
    public PrizeEvaluator prizeEvaluator() {
        return new PrizeEvaluator(List.of(
                new JackpotRule(),
                new FullHouseRule(),
                new SmallPrizeRule()));
    }

    @Bean
    public PayoutCalculator payoutCalculator() {
        return new PayoutCalculator();
    }

    @Bean
    public GameEngine gameEngine(
            SpinGenerator spinGenerator,
            SpinAnalyser spinAnalyser,
            PrizeEvaluator prizeEvaluator,
            PayoutCalculator payoutCalculator) {
        return new GameEngine(spinGenerator, spinAnalyser, prizeEvaluator, payoutCalculator);
    }
}
