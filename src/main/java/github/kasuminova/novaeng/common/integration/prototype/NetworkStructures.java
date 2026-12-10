package github.kasuminova.novaeng.common.integration.prototype;

import ae2.api.orientation.BlockOrientation;
import com.circulation.prototype_eng.api.storage.HatchMode;
import com.circulation.prototype_eng.api.structure.MachineStructure;
import com.circulation.prototype_eng.api.structure.StructureDefinitions;
import com.circulation.prototype_eng.api.structure.StructurePattern;
import com.circulation.prototype_eng.api.structure.StructurePredicate;
import com.circulation.prototype_eng.api.structure.StructurePredicates;
import com.circulation.prototype_eng.block.ComputationHatchBlock;
import com.circulation.prototype_eng.block.EnergyHatchBlock;
import com.circulation.prototype_eng.block.MEResourceHatchBlock;
import com.circulation.prototype_eng.block.ResourceHatchBlock;
import com.circulation.prototype_eng.util.BlockPos2ObjectMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import java.util.List;
import java.util.Objects;

import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.id;

public final class NetworkStructures {
    private NetworkStructures() {
    }

    public static MachineStructure load(String name) {
        String resource = "/assets/novaeng_core/structures/" + name + ".json";
        JsonObject data;
        try (var stream = Objects.requireNonNull(NetworkStructures.class.getResourceAsStream(resource), resource);
             var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            data = new JsonParser().parse(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read network structure " + resource, e);
        }
        List<MachineStructure> children = new ObjectArrayList<>();
        if (data.has("matrix")) {
            JsonObject matrix = data.getAsJsonObject("matrix");
            BlockPos step = position(matrix.getAsJsonObject("step"));
            MachineStructure end = StructureDefinitions.template(id(name + "/matrix_end"), BlockOrientation.NORTH_UP,
                step, false, pattern(matrix.getAsJsonArray("end")), ObjectLists.emptyList(), ObjectLists.emptyList());
            children.add(StructureDefinitions.slice(id(name + "/matrix"), BlockOrientation.NORTH_UP,
                position(matrix.getAsJsonObject("start")), false, pattern(matrix.getAsJsonArray("parts")),
                matrix.get("min").getAsInt(), matrix.get("max").getAsInt(), step, ObjectLists.emptyList(), ObjectLists.singleton(end)));
        }
        return StructureDefinitions.template(id(name + "/shape"), BlockOrientation.NORTH_UP, BlockPos.ORIGIN,
            false, pattern(data.getAsJsonArray("parts")), ObjectLists.emptyList(), children);
    }

    private static BlockPos position(JsonObject value) {
        return new BlockPos(value.get("x").getAsInt(), value.get("y").getAsInt(), value.get("z").getAsInt());
    }

    private static StructurePattern pattern(JsonArray parts) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        for (var element : parts) {
            JsonObject part = element.getAsJsonObject();
            var choices = new ObjectArrayList<StructurePredicate>();
            for (var choice : part.getAsJsonArray("elements")) {
                String token = choice.getAsString();
                choices.add(token.startsWith("#") ? port(token.substring(1)) : state(token));
            }
            cells.put(position(part), StructurePredicates.any(choices));
        }
        return new StructurePattern(cells);
    }

    private static StructurePredicate state(String token) {
        String[] fields = token.split("@", 2);
        ResourceLocation key = new ResourceLocation(fields[0]);
        if (!ForgeRegistries.BLOCKS.containsKey(key)) {
            throw new IllegalArgumentException("Unknown network structure block: " + token);
        }
        Block block = Objects.requireNonNull(ForgeRegistries.BLOCKS.getValue(key));
        return fields.length == 1 ? StructurePredicates.blocks(ObjectLists.singleton(block))
            : StructurePredicates.state(block.getStateFromMeta(Integer.parseInt(fields[1])));
    }

    private static StructurePredicate port(String role) {
        var blocks = new ObjectArrayList<Block>();
        for (Block block : ForgeRegistries.BLOCKS) {
            boolean accepts = switch (role) {
                case "energy" -> block instanceof EnergyHatchBlock hatch && hatch.mode().hasInput();
                case "computer" -> block instanceof ComputationHatchBlock;
                case "input", "output" -> {
                    HatchMode mode = block instanceof ResourceHatchBlock hatch ? hatch.mode()
                        : block instanceof MEResourceHatchBlock hatch ? hatch.mode() : null;
                    yield mode != null && (role.equals("input") ? mode.hasInput() : mode.hasOutput());
                }
                default -> throw new IllegalArgumentException("Unknown network structure port: " + role);
            };
            if (accepts) {
                blocks.add(block);
            }
        }
        if (blocks.isEmpty()) {
            throw new IllegalStateException("No registered PE hatch for " + role);
        }
        return StructurePredicates.blocks(blocks);
    }
}
