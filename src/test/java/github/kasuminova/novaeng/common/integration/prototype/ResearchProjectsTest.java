package github.kasuminova.novaeng.common.integration.prototype;

import com.circulation.prototype_eng.api.research.ResearchRegistry;
import org.junit.jupiter.api.Test;


import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COMPUTE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResearchProjectsTest {
    @Test
    void researchGraphFreezesAndEveryEligibleStationCanSupplyItsProject() {
        var registry = new ResearchRegistry();
        ResearchProjects.register(registry);
        registry.freeze();
        assertEquals(128, registry.all().size());
        for (var definition : registry.all()) {
            var stage = definition.stageForLevel(1);
            assertTrue(stage.researchTier() >= 1 && stage.researchTier() <= 3);
            double limit = stage.resourceLimitsForLevel(1).getDouble(COMPUTE);
            assertTrue(limit > 0);
            for (int tier = stage.researchTier(); tier <= 3; tier++) {
                assertTrue(ResearchProjects.stationRates(tier).getDouble(COMPUTE) >= limit);
            }
            for (var prerequisite : stage.prerequisites().keySet()) {
                assertTrue(registry.require(prerequisite).researchTierForLevel(1) <= stage.researchTier());
            }
        }
    }

}
