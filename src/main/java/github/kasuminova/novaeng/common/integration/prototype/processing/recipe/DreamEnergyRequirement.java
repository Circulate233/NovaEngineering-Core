package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.circulation_networks.api.EnergyAmount;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeParallelism;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.storage.ResourceReservation;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DreamEnergyState;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.DreamEnergyCoreController;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * Probes never change the balance.
 */
public record DreamEnergyRequirement(long threshold, long cost, int transfer, boolean upgrade) {
    public static final RecipeRequirementType<DreamEnergyRequirement> TYPE =
        new RecipeRequirementType<>(id("dream_energy_core/buffer_io"), new System());

    private static RequirementTransaction blocked(String message) {
        return new RequirementTransaction() {
            @Override
            public ProcessResult result() {
                return new ProcessResult.Blocked(message);
            }

            @Override
            public void commit() {
            }

            @Override
            public void rollback() {
            }
        };
    }

    private static RequirementTransaction change(DreamEnergyCoreController controller, EnergyAmount amount,
                                                 boolean input, RequirementTransaction physical) {
        return new RequirementTransaction() {
            private boolean reserved;

            @Override
            public ProcessResult result() {
                if (!input && !reserved && !controller.hasEnergy(amount))
                    return new ProcessResult.Blocked("text.novaeng_core.dream.insufficient");
                return physical.result();
            }

            @Override
            public List<? extends ResourceReservation> reservations() {
                return physical.reservations();
            }

            @Override
            public boolean prepareCommit() {
                if (!physical.prepareCommit()) return false;
                if (input) return true;
                reserved = controller.tryExtract(amount);
                return reserved;
            }

            @Override
            public void commit() {
                physical.commit();
            }

            @Override
            public boolean validateCommit() {
                return physical.validateCommit();
            }

            @Override
            public void complete() {
                try {
                    physical.complete();
                    if (input) controller.receive(amount);
                } finally {
                    amount.recycle();
                }
            }

            @Override
            public void rollback() {
                try {
                    if (reserved) controller.receive(amount);
                    physical.rollback();
                } finally {
                    amount.recycle();
                }
            }
        };
    }

    private static final class System implements RecipeRequirementSystem<DreamEnergyRequirement> {
        @Override
        public RequirementTransaction start(RecipeProcess process, RecipeRequirement<DreamEnergyRequirement> requirement) {
            var payload = requirement.payload();
            var controller = (DreamEnergyCoreController) process.owner();
            var state = DreamEnergyState.get(controller);
            if (payload.upgrade && !state.dreamVoid())
                return blocked("text.novaeng_core.dream.upgrade");
            if (!controller.hasEnergy(payload.threshold)) return blocked("text.novaeng_core.dream.insufficient");
            if (payload.transfer != 0) {
                if (state.wireless()) return blocked("text.novaeng_core.dream.wireless");
                return RequirementTransaction.SUCCESS;
            }
            if (payload.cost == 0) return RequirementTransaction.SUCCESS;
            var cost = EnergyAmount.obtain(payload.cost).multiply(RecipeParallelism.effective(process));
            return change(controller, cost, false, RequirementTransaction.SUCCESS);
        }

        @Override
        public RequirementTransaction tick(RecipeProcess process, RecipeRequirement<DreamEnergyRequirement> requirement) {
            var payload = requirement.payload();
            if (payload.transfer == 0) return RequirementTransaction.SUCCESS;
            var controller = (DreamEnergyCoreController) process.owner();
            var state = DreamEnergyState.get(controller);
            if (state.wireless()) return blocked("text.novaeng_core.dream.wireless");
            long amount = state.transfer();
            if (payload.transfer < 0 && !controller.hasEnergy(amount))
                return blocked("text.novaeng_core.dream.insufficient");
            var io = new EnergyRequirement(0, payload.transfer > 0 ? amount : 0, payload.transfer < 0 ? amount : 0, 0, false);
            var physical = RecipeRequirements.ENERGY.system().tick(process,
                RecipeRequirements.ENERGY.requirement(requirement.id(), io));
            return change(controller, EnergyAmount.obtain(amount), payload.transfer > 0, physical);
        }
    }
}
