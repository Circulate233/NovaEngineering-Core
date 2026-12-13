package github.kasuminova.novaeng.common.integration.prototype.processing.controller;

import ae2.api.orientation.BlockOrientation;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.machine.MachineControllerBlockEntity;

public final class GeocentricDrillBlockEntity extends MachineControllerBlockEntity {
    @SuppressWarnings("unused") // Forge constructs registered tile entities reflectively.
    public GeocentricDrillBlockEntity() {
    }

    public GeocentricDrillBlockEntity(MachineType type, BlockOrientation orientation) {
        super(type, orientation);
    }
}
