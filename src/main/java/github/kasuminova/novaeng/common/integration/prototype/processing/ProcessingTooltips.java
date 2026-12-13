package github.kasuminova.novaeng.common.integration.prototype.processing;

import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class ProcessingTooltips {
    private ProcessingTooltips() {
    }

    @SubscribeEvent
    public static void tooltips(ItemTooltipEvent event) {
        var name = event.getItemStack().getItem().getRegistryName();
        if (name == null) return;
        if (name.getNamespace().equals("ae2") && name.getPath().equals("quantum_entangled_singularity")) {
            var tag = event.getItemStack().getTagCompound();
            if (tag == null || !tag.hasKey("entangled_singularity_id", 99)) {
                if (tag != null && tag.hasKey("freq", 99)) {
                    event.getToolTip().add(I18n.format("new.ae2.singularity.tooltips2", tag.getLong("freq")));
                } else {
                    add(event, "new.ae2.singularity.tooltips1");
                }
            }
        }
        if (!name.getNamespace().equals(Tags.MOD_ID)) return;
        switch (name.getPath()) {
            case "assembly_line_plus_controller" -> {
                add(event, "new.assembly_line_plus.tooltip0");
                add(event, "new.assembly_line_plus.tooltip1");
                add(event, "new.assembly_line_plus.tooltip2");
            }
            case "alfheim_portal_controller" -> add(event, "new.alfheim_portal.tooltip0");
            case "advanced_liquid_conversion_machine_controller" ->
                add(event, "tooltip.novaeng_core.advanced_liquid_conversion.hatch");
            case "additional_component_0", "additional_component_1", "additional_component_2",
                 "additional_component_3", "additional_component_raw_ore" ->
                add(event, "tooltip.novaeng_core.mining.upgrade_item");
            case "awakened_draconium_plasma_nozzle" -> {
                add(event, "tooltip.novaeng_core.draconic_equipment.slot");
                add(event, "new.pack_materials.awakened.tooltips2");
            }
            case "chaostic_draconium_resonant_tube" -> {
                add(event, "tooltip.novaeng_core.draconic_equipment.slot");
                add(event, "new.pack_materials.chaostic.tooltips2");
            }
            case "biogas_generator_controller" -> add(event, "new.biogas_generator.tooltip0");
            case "biogenic_simulation_computer_controller" -> {
                add(event, "new.biogenic_simulation_computer.tooltip0");
                add(event, "new.biogenic_simulation_computer.tooltip1");
                add(event, "new.biogenic_simulation_computer.tooltip2");
            }
            case "board_assembly_room_controller" -> add(event, "new.board_assembly_room.tooltip0");
            case "bot_crafter_controller" -> add(event, "tooltip.novaeng_core.bot_crafter.hatch");
            case "di_ci_controller" -> add(event, "tooltip.novaeng_core.di_ci.hatch");
            case "draconic_reactor_controller" -> add(event, "new.draconic_reactor.tooltip1");
            case "dream_energy_core_controller" -> add(event, "tooltip.novaeng_core.dream_energy_core");
            case "dyson_ball_management_center_controller" -> add(event, "tooltip.novaeng_core.dyson_center");
            case "dyson_cloud_receiver_controller" -> {
                add(event, "novaeng.dyson.jei.receiver_slots");
                add(event, "tooltip.novaeng_core.dyson_receiver");
            }
            case "dyson_cloud_transmitter_controller" -> add(event, "novaeng.dyson.jei.station");
            case "dyson_cloud_energy_receiver_controller" ->
                add(event, "tooltip.novaeng_core.dyson_cloud_energy_receiver");
            case "eco_y6_controller" -> {
                add(event, "tooltip.novaeng_core.eco_y6.energy_hatch");
                add(event, "tooltip.novaeng_core.eco_y6.item_hatch");
            }
            case "eco_y7_controller" -> {
                add(event, "novaeng.eco_y7.gui.settings");
                add(event, "tooltip.novaeng_core.eco_y7.energy_hatch");
            }
            case "energy_crystal_controller" -> {
                add(event, "tooltip.novaeng_core.energy_crystal.fluid_hatches");
                add(event, "tooltip.novaeng_core.energy_crystal.item_hatch");
            }
            case "energy_liquefier_controller" -> add(event, "tooltip.novaeng_core.energy_liquefier");
            case "engineering_inscriber_controller" -> add(event, "tooltip.novaeng_core.engineering_inscriber.hatch");
            case "falling_star_controller" -> add(event, "novaeng.falling_star.jei.ports");
            case "geocentric_drill_controller" -> add(event, "tooltip.novaeng_core.mining.inventory");
            case "small_ore_drill_controller" -> {
                add(event, "tooltip.novaeng_core.mining.local_single");
                add(event, "tooltip.novaeng_core.mining.upgrades");
            }
            case "mineral_extractor_controller" -> {
                add(event, "tooltip.novaeng_core.mining.local_area");
                add(event, "tooltip.novaeng_core.mining.upgrades");
            }
            case "mana_ore_drill_controller", "orichalcos_drill_controller",
                 "void_miner_controller", "different_world_controller" -> {
                add(event, "tooltip.novaeng_core.mining.inventory");
                add(event, "tooltip.novaeng_core.mining.remote");
            }
            case "ion_generator_controller" -> {
                add(event, "new.ion_generator.tooltip0");
                add(event, "tooltip.novaeng_core.ion_generator.hatch");
            }
            case "large_sieving_machine_controller" -> {
                add(event, "new.large_sieving_machine.tooltip0");
                add(event, "tooltip.novaeng_core.large_sieving_machine.hatch");
            }
            case "life_extracts_altar_controller" -> add(event, "tooltip.novaeng_core.life_extracts_altar.binding");
            case "material_isomers_controller" -> add(event, "new.material_isomers.tooltip0");
            case "material_sequence_processing_controller" -> {
                add(event, "tooltip.novaeng_core.material_sequence_processing");
                add(event, "new.material_sequence_processing.tooltip2");
            }
            case "mk2_controller" -> add(event, "new.mk2.tooltip0");
            case "mm_altar_controller" -> add(event, "tooltip.novaeng_core.blood_altar");
            case "molten_casting_controller" -> {
                add(event, "tooltip.novaeng_core.molten_casting");
                add(event, "tooltip.novaeng_core.draconic_equipment");
            }
            case "neutron_activator_controller" -> add(event, "tooltip.novaeng_core.neutron_activator.hatch");
            case "orbital_framework_launch_site_controller" -> {
                add(event, "tooltip.novaeng_core.dyson_link");
                add(event, "new.orbital_framework_launch_site.tooltip2");
            }
            case "phaseinsolator_controller" -> add(event, "new.phaseinsolator.tooltip1");
            case "phaselense_controller" -> add(event, "tooltip.novaeng_core.phaselense.hatch");
            case "precision_assembler_controller" -> {
                add(event, "new.precision_assembler.tooltip0");
                add(event, "tooltip.novaeng_core.draconic_equipment");
                add(event, "tooltip.novaeng_core.precision_power_hatch");
            }
            case "purpur_furance_controller", "purpur_smelting_plant_controller", "melodic_smelting_plant_controller" ->
                add(event, "tooltip.novaeng_core.furnace_experience");
            case "reactor_ic2_2_controller" -> add(event, "novaeng.reactor_ic2_2.jei.speed");
            case "spirit_forge_controller" -> add(event, "tooltip.novaeng_core.spirit_forge");
            case "stellaformer_controller" -> add(event, "tooltip.novaeng_core.stellaformer.hatch");
            case "stellargenerator_controller" -> add(event, "tooltip.novaeng_core.stellargenerator.alloy");
            case "tidal_generator_controller" -> add(event, "tooltip.novaeng_core.tidal_generator.alloy");
            case "tokmak_reactor_controller" -> add(event, "new.tokmak_reactor.tooltip0");
            case "transition_orbit_emitter_controller" -> {
                add(event, "tooltip.novaeng_core.dyson_link");
                add(event, "tooltip.novaeng_core.transition_orbit_emitter");
            }
            case "ultra_zero_point_vacuum_displacer_casing_controller" ->
                add(event, "new.ultra_zero_point_vacuum_displacer_casing.tooltip0");
            case "ultra_zero_point_vacuum_displacer_core_controller" ->
                add(event, "new.ultra_zero_point_vacuum_displacer_core.tooltip0");
            case "ultra_zero_point_vacuum_displacer_controller" ->
                add(event, "new.ultra_zero_point_vacuum_displacer.tooltip0");
            case "xihe_star_creation_device_controller" -> add(event, "novaeng.xihe.jei.ignition");
            default -> {
            }
        }
    }

    private static void add(ItemTooltipEvent event, String key) {
        event.getToolTip().add(I18n.format(key));
    }
}
