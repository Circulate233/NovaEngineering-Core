package github.kasuminova.novaeng.common.integration.prototype;

import com.circulation.prototype_eng.api.network.resource.NetworkResourceType;
import com.circulation.prototype_eng.api.research.ResearchDefinition;
import com.circulation.prototype_eng.api.research.ResearchLevelStage;
import com.circulation.prototype_eng.api.research.ResearchRegistrationEvent;
import com.circulation.prototype_eng.api.research.ResearchRegistry;
import com.circulation.prototype_eng.api.research.ResearchResourceFormula;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMaps;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COMPUTE;
import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ResearchProjects {
    private static final List<ResearchDefinition> PROJECTS = ObjectArrayList.of(
        research("mach_crafter", 1, 24000L, 6000D),
        research("mechanical_housing_molding_machine", 1, 8000L, 6000D, "mach_crafter"),
        research("board_assembly_room", 1, 12000L, 9000D, "mach_crafter"),
        research("cpu_t1", 1, 32000L, 24000D, "board_assembly_room"),
        research("large_sieving_machine", 1, 16000L, 12000D, "mach_crafter"),
        research("small_ore_drill", 1, 16000L, 12000D, "large_sieving_machine"),
        research("purpur_furnace", 1, 6000L, 3000D, "small_ore_drill"),
        research("gas_generator", 1, 12000L, 9000D, "mach_crafter"),
        research("hybird_generator", 1, 15000L, 15000D, "gas_generator"),
        research("starlight_well", 1, 24000L, 18000D, "mach_crafter"),
        research("item_shredder", 1, 16000L, 48000D, "mach_crafter"),
        research("high_temp_melting_factory", 1, 18000L, 72000D, "mach_crafter"),
        research("solar_panel_0", 1, 24000L, 144000D, "mach_crafter"),
        research("biogas_generator", 1, 24000L, 168000D, "mach_crafter"),
        research("engineering_inscriber", 1, 12000L, 84000D, "mach_crafter"),
        research("covalent_overloader", 1, 12000L, 96000D, "mach_crafter"),
        research("mineral_extractor", 1, 24000L, 216000D, "small_ore_drill"),
        research("beng", 1, 24000L, 240000D, "mach_crafter"),
        research("the_original_theory_of_magic", 1, 48000L, 528000D, "mach_crafter"),
        research("machine_arm", 1, 24000L, 360000D, "mach_crafter"),
        research("cpu_t2", 1, 72000L, 1080000D, "machine_arm"),
        research("reactor_ic2_2", 1, 24000L, 360000D, "machine_arm"),
        research("theory_of_astral", 1, 48000L, 720000D, "the_original_theory_of_magic"),
        research("weather_generator", 1, 24000L, 600000D, "machine_arm"),
        research("large_electrolyzer", 1, 24000L, 600000D, "machine_arm"),
        research("chemical_complex", 1, 24000L, 600000D, "machine_arm"),
        research("purpur_smelting_plant", 1, 24000L, 720000D, "high_temp_melting_factory", "machine_arm"),
        research("large_metallurgical_complex", 1, 24000L, 720000D, "high_temp_melting_factory", "machine_arm"),
        research("numerical_control_machine", 1, 24000L, 720000D, "machine_arm"),
        research("void_miner", 1, 24000L, 840000D, "mineral_extractor", "machine_arm"),
        research("ion_generator", 1, 24000L, 1080000D, "machine_arm"),
        research("extendable_digital_storage_subsystem_l4", 1, 24000L, 3240000D, "ion_generator", "machine_arm"),
        research("extendable_fabricator_subsystem", 1, 24000L, 3240000D, "extendable_digital_storage_subsystem_l4", "machine_arm"),
        research("extendable_calculator_subsystem", 1, 24000L, 3240000D, "extendable_digital_storage_subsystem_l4", "machine_arm"),
        research("atomic_furnace_project", 1, 24000L, 3240000D, "machine_arm"),
        research("neural_network", 1, 72000L, 4680000D, "cpu_t2"),
        research("solar_panel_1", 1, 24000L, 1560000D, "solar_panel_0", "machine_arm"),
        research("iridescentobservatory", 1, 24000L, 1560000D, "theory_of_astral", "machine_arm"),
        research("phaseinsolator", 1, 24000L, 1560000D, "iridescentobservatory", "machine_arm"),
        research("phaselense", 1, 24000L, 1560000D, "large_metallurgical_complex", "iridescentobservatory", "machine_arm"),
        research("advanced_theory_of_magic", 1, 48000L, 3120000D, "theory_of_astral", "the_original_theory_of_magic"),
        research("shining_with_the_stars", 1, 24000L, 1560000D, "iridescentobservatory"),
        research("mineral_dissolver", 1, 24000L, 1680000D, "machine_arm"),
        research("neutron_activator", 1, 24000L, 1920000D, "machine_arm"),
        research("alfheim_portal", 1, 36000L, 3600000D, "advanced_theory_of_magic", "machine_arm"),
        research("precision_assembler", 1, 72000L, 7200000D, "machine_arm"),
        research("bootes_ritual", 1, 24000L, 2400000D, "phaseinsolator", "shining_with_the_stars"),
        research("zhuixing", 1, 24000L, 2520000D, "precision_assembler", "machine_arm"),
        research("emo", 1, 24000L, 2520000D, "precision_assembler", "machine_arm"),
        research("life_extracts_altar", 1, 24000L, 2520000D, "precision_assembler", "machine_arm"),
        research("soul_fabrication_ritual_builder", 1, 24000L, 2640000D, "life_extracts_altar"),
        research("field_generator_v1", 1, 24000L, 2760000D, "precision_assembler"),
        research("mineralis_ritual", 1, 24000L, 2760000D, "phaselense", "shining_with_the_stars"),
        research("different_world", 1, 24000L, 3120000D, "void_miner", "precision_assembler"),
        research("material_entropy_converter", 1, 24000L, 3120000D, "ion_generator", "precision_assembler"),
        research("plentiful_crystal", 1, 24000L, 2832000D, "field_generator_v1", "precision_assembler"),
        research("mana_collector", 1, 24000L, 3480000D, "advanced_theory_of_magic", "field_generator_v1", "precision_assembler"),
        research("illum_pool", 1, 24000L, 3480000D, "advanced_theory_of_magic", "shining_with_the_stars", "mana_collector"),
        research("black_dragon_lotus", 1, 24000L, 3840000D, "plentiful_crystal", "mana_collector"),
        research("fluix_factory", 1, 24000L, 3840000D, "field_generator_v1"),
        research("mana_ore_drill", 1, 24000L, 4200000D, "black_dragon_lotus", "mineral_extractor", "precision_assembler"),
        research("perfect_theory_of_magic", 1, 24000L, 4560000D, "advanced_theory_of_magic"),
        research("crystal_injector", 1, 24000L, 4560000D, "precision_assembler", "perfect_theory_of_magic"),
        research("energy_releaser", 1, 24000L, 4560000D, "crystal_injector", "precision_assembler"),
        research("di_ci", 1, 24000L, 4920000D, "precision_assembler"),
        research("energy_converter", 1, 24000L, 4920000D, "advanced_theory_of_magic", "precision_assembler"),
        research("advanced_liquid_conversion_machine", 1, 24000L, 4920000D, "precision_assembler"),
        research("neutron_accretion_plate", 1, 24000L, 5280000D, "precision_assembler"),
        research("orichalcos_drill", 1, 24000L, 5640000D, "perfect_theory_of_magic", "mana_ore_drill"),
        research("stellargenerator", 1, 24000L, 5640000D, "iridescentobservatory", "precision_assembler", "perfect_theory_of_magic"),
        research("phase_planet_traction_tower", 1, 24000L, 6000000D, "di_ci", "iridescentobservatory"),
        research("the_eve_of_a_technological_revolution", 1, 72000L, 18000000D, "precision_assembler"),
        research("extendable_digital_storage_subsystem_l6", 1, 24000L, 6000000D, "extendable_digital_storage_subsystem_l4", "the_eve_of_a_technological_revolution", "precision_assembler"),
        research("eco_y6", 1, 36000L, 9000000D, "the_eve_of_a_technological_revolution", "crystal_injector", "precision_assembler"),
        research("chaos_in_the_depths_of_the_stars", 2, 36000L, 7740000D, "advanced_theory_of_magic", "shining_with_the_stars"),
        research("pelotrio_ritual", 2, 24000L, 5160000D, "chaos_in_the_depths_of_the_stars"),
        research("assembly_line", 2, 24000L, 5160000D, "the_eve_of_a_technological_revolution", "precision_assembler"),
        research("draconic_reactor", 2, 36000L, 15300000D, "assembly_line"),
        research("theory_of_dyson_cloud", 2, 72000L, 33480000D, "assembly_line"),
        research("energy_conversion_station", 2, 24000L, 13560000D, "assembly_line", "energy_converter"),
        research("jingcu", 2, 72000L, 51480000D, "assembly_line", "life_extracts_altar"),
        research("cpu_t3", 2, 72000L, 51480000D, "assembly_line", "cpu_t2"),
        research("stellaformer", 2, 24000L, 17160000D, "iridescentobservatory", "assembly_line"),
        research("melodic_smelting_plant", 2, 36000L, 25740000D, "assembly_line", "purpur_smelting_plant"),
        research("material_isomers", 2, 24000L, 17160000D, "assembly_line", "material_entropy_converter"),
        research("energy_crystal", 2, 24000L, 65160000D, "assembly_line", "crystal_injector"),
        research("neutron_particle_crystal", 2, 24000L, 89160000D, "assembly_line", "neutron_accretion_plate"),
        research("eco_y7", 2, 48000L, 178320000D, "assembly_line", "eco_y6"),
        research("extendable_digital_storage_subsystem_l9", 2, 24000L, 89160000D, "extendable_digital_storage_subsystem_l6", "the_eve_of_a_technological_revolution", "precision_assembler"),
        research("pristine", 2, 24000L, 89160000D, "assembly_line"),
        research("basic_material_research", 2, 24000L, 89160000D, "eco_y7"),
        research("tokmak_reactor", 2, 48000L, 202320000D, "the_eve_of_a_technological_revolution", "assembly_line"),
        research("eco_t7", 2, 24000L, 113160000D, "perfect_theory_of_magic", "mana_collector"),
        research("dream_energy_core", 2, 36000L, 151740000D, "alfheim_portal", "energy_converter"),
        research("ultra_zero_point_vacuum_displacer_core", 2, 36000L, 187740000D, "tokmak_reactor", "energy_crystal"),
        research("beyond_limits", 2, 72000L, 375480000D, "eco_y7"),
        research("simulation", 3, 24000L, 168000000D, "eco_y7"),
        research("tidal_generator", 3, 48000L, 274320000D, "beyond_limits", "tokmak_reactor", "shining_with_the_stars"),
        research("cpu_t4", 3, 72000L, 533880000D, "beyond_limits", "cpu_t3"),
        research("alppm", 3, 36000L, 634140000D, "beyond_limits", "material_isomers"),
        research("energy_crystal_beta", 3, 36000L, 695340000D, "beyond_limits", "energy_crystal"),
        research("cpu_t5", 3, 72000L, 1390680000D, "cpu_t4"),
        research("atomic_reconstructor", 3, 72000L, 1513080000D, "cpu_t5"),
        research("ultra_zero_point_vacuum_displacer_casing", 3, 48000L, 1008720000D, "ultra_zero_point_vacuum_displacer_core", "energy_crystal_beta"),
        research("research_mineral_utilization_0", 1, 12000L, 120000D, "small_ore_drill"),
        research("additional_component_loading_0", 1, 12000L, 120000D, "small_ore_drill"),
        research("additional_component_loading_raw_ore", 1, 12000L, 120000D, "small_ore_drill"),
        research("research_mineral_utilization_1", 2, 1200L, 558000D, "research_mineral_utilization_0", "assembly_line"),
        research("additional_component_loading_1", 2, 1200L, 558000D, "research_mineral_utilization_0", "assembly_line"),
        research("research_mineral_utilization_2", 3, 2400L, 16800000D, "research_mineral_utilization_1", "cpu_t4"),
        research("additional_component_loading_2", 3, 2400L, 16800000D, "research_mineral_utilization_1", "cpu_t4"),
        research("additional_component_loading_ex", 3, 2400L, 16800000D, "research_mineral_utilization_2", "additional_component_loading_2", "atomic_reconstructor", "cpu_t5"),
        research("assembly_line_plus", 3, 48000L, 754320000D, "atomic_reconstructor"),
        research("star_collapser", 3, 48000L, 994320000D, "atomic_reconstructor"),
        research("secrets_of_the_planetary_depths", 3, 36000L, 673740000D, "eco_y7", "additional_component_loading_ex", "orichalcos_drill"),
        research("cnrc", 3, 48000L, 1474320000D, "star_collapser", "eco_y7"),
        research("regeneration_machine", 3, 48000L, 2674320000D, "star_collapser"),
        research("law_of_cycles", 3, 72000L, 4731480000D, "regeneration_machine"),
        research("ultra_zero_point_vacuum_displacer", 3, 48000L, 5074320000D, "law_of_cycles", "ultra_zero_point_vacuum_displacer_casing"),
        research("starburst_reactor", 3, 60000L, 9342900000D, "law_of_cycles"),
        research("supercritical_shifting", 3, 72000L, 11211480000D, "law_of_cycles", "energy_crystal_beta"),
        research("breakthrough_world", 3, 144000L, 88662960000D, "supercritical_shifting"),
        research("the_paradox_of_space_time", 3, 288000L, 191725920000D, "breakthrough_world"),
        research("truemelonfusion", 3, 1L, 1D, "assembly_line"),
        research("dyson_sphere", 2, 36000L, 187740000D, "tokmak_reactor", "theory_of_dyson_cloud"),
        research("dyson_sphere_v2", 3, 56000L, 824040000D, "dyson_sphere"),
        research("dyson_sphere_v3", 3, 48000L, 5074320000D, "dyson_sphere_v2"),
        research("artificial_supernova", 3, 60000L, 9342900000D, "dyson_sphere_v3")
    );

    private ResearchProjects() {
    }

    @SubscribeEvent
    public static void register(ResearchRegistrationEvent event) {
        register(event.registry());
    }

    static void register(ResearchRegistry registry) {
        for (var project : PROJECTS) registry.register(project);
    }

    static List<ResearchDefinition> definitions() {
        return PROJECTS;
    }

    private static ResearchDefinition research(String name, int tier, long durationTicks, double compute, String... prerequisites) {
        var stage = ResearchLevelStage.builder(1, 1)
                                      .researchTier(tier)
                                      .durationTicks(durationTicks)
                                      .resourceFormula(ResearchResourceFormula.builder().constant(COMPUTE, compute).build());
        for (var prerequisite : prerequisites) stage.prerequisite(id(prerequisite), 1);
        return ResearchDefinition.builder(id(name)).maxLevel(1).stage(stage.build()).build();
    }

    public static Reference2DoubleMap<NetworkResourceType> stationRates(int tier) {
        double maximum = 0;
        for (var project : PROJECTS) {
            var stage = project.stageForLevel(1);
            if (stage.researchTier() <= tier)
                maximum = Math.max(maximum, stage.resourceLimitsForLevel(1).getDouble(COMPUTE));
        }
        return Reference2DoubleMaps.singleton(COMPUTE, maximum);
    }
}
