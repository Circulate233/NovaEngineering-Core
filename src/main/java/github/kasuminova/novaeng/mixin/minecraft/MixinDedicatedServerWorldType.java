package github.kasuminova.novaeng.mixin.minecraft;

import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.PropertyManager;
import net.minecraft.world.WorldType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xy177.farmersfuturedelight.common.world.FFDWorldTypes;

@Mixin(DedicatedServer.class)
public abstract class MixinDedicatedServerWorldType {
    @Shadow
    private PropertyManager settings;

    @Redirect(method = "init", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/WorldType;byName(Ljava/lang/String;)Lnet/minecraft/world/WorldType;"))
    private WorldType nova$lockWorldType(String requestedType) {
        var type = FFDWorldTypes.EXTENDED;
        settings.setProperty("level-type", type.getName());
        settings.saveProperties();
        return type;
    }
}
