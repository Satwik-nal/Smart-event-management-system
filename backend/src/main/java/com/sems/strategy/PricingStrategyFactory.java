package com.sems.strategy;

import com.sems.entity.enums.PricingMode;
import org.springframework.stereotype.Component;

/**
 * Factory Pattern selecting the appropriate PricingStrategy implementation.
 */
@Component
public class PricingStrategyFactory {

    private final StandardPricingStrategy standard;
    private final EarlyBirdPricingStrategy earlyBird;
    private final DynamicDemandPricingStrategy dynamicDemand;

    public PricingStrategyFactory(
            StandardPricingStrategy standard,
            EarlyBirdPricingStrategy earlyBird,
            DynamicDemandPricingStrategy dynamicDemand) {
        this.standard = standard;
        this.earlyBird = earlyBird;
        this.dynamicDemand = dynamicDemand;
    }

    public PricingStrategy getStrategy(PricingMode mode) {
        if (mode == null) return standard;
        return switch (mode) {
            case EARLY_BIRD -> earlyBird;
            case DYNAMIC -> dynamicDemand;
            case STANDARD -> standard;
        };
    }
}
