package github.kasuminova.novaeng.mixin.minecraft;

import net.minecraft.client.resources.Locale;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.io.IOException;
import java.io.InputStream;

@Mixin(Locale.class)
public interface InvokerLocale {
    @Invoker("loadLocaleData")
    void nova$loadLocaleData(InputStream stream) throws IOException;

    @Invoker("checkUnicode")
    void nova$checkUnicode();
}
