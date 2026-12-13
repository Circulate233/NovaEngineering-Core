package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.BloodMagicRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import crazypants.enderio.machines.init.MachineObject;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SoulFabricationRitualBuilderMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SoulFabricationRitualBuilderRecipes {
    private static final ResourceLocation RESOURCES = id("soul_fabrication_ritual_builder/resources");
    private static final ResourceLocation LIFE_ESSENCE = id("soul_fabrication_ritual_builder/life_essence");
    private static final ResourceLocation SPAWNER = id("soul_fabrication_ritual_builder/spawner");

    private SoulFabricationRitualBuilderRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var spawner = RecipeRequirements.SELECTIVE.requirement(SPAWNER, new SelectiveRequirement(
            ObjectList.of(
                presence("soul_fabrication_ritual_builder/powered_spawner", item(MachineObject.block_powered_spawner.getBlock(), 0, 1)),
                presence("soul_fabrication_ritual_builder/no_spawner")),
            ObjectLists.singleton(new SelectiveModifierDescriptor(id("soul_fabrication_ritual_builder/spawner_speed"), CallbackThread.ASYNC, context -> {
                if (context.candidateIndex() == 0) context.mulProcessSpeed("spawner_speed", 100);
            }))));
        var crystal = presence("soul_fabrication_ritual_builder/activation_crystal", item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 1, 1));

        var monsterSoul = new RecipeBuilder(id("soul_fabrication_ritual_builder/monster_soul"), 7_200)
            .addRequirement(BloodMagicRequirements.lifeEssence(LIFE_ESSENCE, 0, 2, 0, 0))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_SNARE, 0, 1))
            .addRequirement(presence("soul_fabrication_ritual_builder/sentient_sword", item(RegistrarBloodMagicItems.SENTIENT_SWORD, 0, 1)))
            .addRequirement(crystal)
            .addRequirement(spawner)
            .addOutput(RESOURCES, taggedItem(RegistrarBloodMagicItems.MONSTER_SOUL, 0, 1, tag -> tag.setInteger("souls", 120)))
            .build();
        var mobSoul = new RecipeBuilder(id("soul_fabrication_ritual_builder/mob_soul"), 3_600)
            .addRequirement(BloodMagicRequirements.lifeEssence(LIFE_ESSENCE, 0, 2, 0, 0))
            .addRequirement(presence("soul_fabrication_ritual_builder/sacrificial_dagger",
                item(RegistrarBloodMagicItems.SACRIFICIAL_DAGGER, 0, 1)))
            .addRequirement(crystal)
            .addRequirement(spawner)
            .addOutput(RESOURCES, taggedItem(DEFeatures.mobSoul, 0, 1,
                tag -> tag.setString("EntityName", "farmingforblockheads:merchant")))
            .build();
        var dragonEgg = new RecipeBuilder(SoulFabricationRitualBuilderMachine.DRAGON_EGG_RECIPE, 600)
            .addRequirement(BloodMagicRequirements.lifeEssence(LIFE_ESSENCE, 0, 250, 0, 0))
            .addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 1))
            .addOutput(RESOURCES, item(Blocks.DRAGON_EGG, 0, 1));
        itemInput(dragonEgg, RESOURCES, item(DEFeatures.mobSoul, 0, 1));

        compute(event, monsterSoul, 100);
        compute(event, mobSoul, 100);
        register(event, new DefaultRecipePool(SoulFabricationRitualBuilderMachine.POOL_ID, SoulFabricationRitualBuilderMachine.TITLE,
            ObjectList.of(monsterSoul, mobSoul, dragonEgg.build())));
    }
}
