package github.kasuminova.novaeng.common.integration.prototype.processing.controller;

import ae2.api.orientation.BlockOrientation;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import com.circulation.prototype_eng.block.MachineControllerBlock;
import com.circulation.prototype_eng.machine.MachineControllerBlockEntity;
import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.util.data.Vector3;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import vazkii.botania.common.Botania;

import java.awt.Color;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * This tick hook only consumes the synchronized client display facts.
 */
public final class IllumPoolControllerTile extends MachineControllerBlockEntity implements ITickable {
    private static final BlockPos[] CRYSTALS = {
        new BlockPos(3, 2, 6), new BlockPos(-3, 2, 6),
        new BlockPos(3, 2, 0), new BlockPos(-3, 2, 0)
    };

    private static final Color GOLD = new Color(0xFFD700);
    private static final Color CYAN = new Color(0x98F5FF);
    private BlockOrientation effectOrientation;
    private BlockPos effectOrigin;
    private BlockPos center;
    private BlockPos start;
    private BlockPos[] targets;

    @SuppressWarnings("unused") // Forge restores this registered tile through its public no-argument constructor.
    public IllumPoolControllerTile() {
    }

    private IllumPoolControllerTile(MachineType type, BlockOrientation orientation) {
        super(type, orientation);
    }

    public static MachineControllerBlock<IllumPoolControllerTile> block(MachineType type) {
        return new MachineControllerBlock<>(type, id("illum_pool_controller"), IllumPoolControllerTile.class) {
            @Override
            protected IllumPoolControllerTile createController(World world, IBlockState state) {
                return new IllumPoolControllerTile(type(), getOrientation(state));
            }
        };
    }

    @Override
    public void update() {
        super.update();
        if (world.isRemote && formed()) clientEffects();
    }

    @SideOnly(Side.CLIENT)
    private void clientEffects() {
        var snapshot = dataSnapshot();
        if (snapshot == null || snapshot.machine() == null) return;
        NBTTagCompound data = snapshot.machine().data().getCompoundTag("IllumPool");
        var orientation = orientation();
        if (effectOrientation != orientation || !pos.equals(effectOrigin)) {
            effectOrientation = orientation;
            effectOrigin = pos;
            var rotation = StructureTransform.of(orientation);
            center = rotation.applyAt(pos, new BlockPos(0, 1, 3));
            start = rotation.applyAt(pos, new BlockPos(0, 5, 3));
            targets = new BlockPos[CRYSTALS.length];
            for (int i = 0; i < targets.length; i++) targets[i] = rotation.applyAt(pos, CRYSTALS[i]);
        }
        var random = world.rand;
        boolean starlight = data.getString("Mode").equals("starlightCatalyst");
        int wisps = random.nextInt(Math.round(Math.max(data.getInteger("Mana") / 10_000_000F * 11, 2F)));
        for (int i = 0; i < wisps; i++) {
            float size = random.nextFloat() / 3;
            float r = starlight ? .9F : random.nextFloat();
            float g = starlight ? .9F : random.nextFloat();
            float b = starlight ? 1F : random.nextFloat();
            Botania.proxy.wispFX(center.getX() + .5 + random.nextFloat() * 4 - 2,
                center.getY() + .5 + random.nextFloat(), center.getZ() + .5 + random.nextFloat() * 4 - 2,
                r, g, b, size, -random.nextFloat() / 15F, 2);
        }
        boolean active = false;
        for (var host : snapshot.hosts()) {
            for (var slot : host.slots()) {
                if (slot.process() != null) {
                    active = true;
                    break;
                }
            }
            if (active) break;
        }
        if (!active) return;
        int sparkles = 3 + Math.min(data.getInteger("Parallelism") / 40, 4);
        for (int i = 0; i < sparkles; i++) {
            float r = starlight ? .9F : random.nextFloat();
            float g = starlight ? .9F : random.nextFloat();
            float b = starlight ? 1F : random.nextFloat();
            Botania.proxy.sparkleFX(center.getX() + .5 + random.nextFloat() * 4 - 2,
                center.getY() + .5 + random.nextFloat(), center.getZ() + .5 + random.nextFloat() * 4 - 2,
                r, g, b, .8F + .8F * random.nextFloat(), 20);
        }
        if (random.nextBoolean()) {
            Color color = data.getInteger("Illum") > 0 && random.nextBoolean() ? GOLD : CYAN;
            var target = targets[random.nextInt(targets.length)];
            AstralSorcery.proxy.fireLightning(world,
                new Vector3(start.getX() + .5, start.getY() + .5, start.getZ() + .5),
                new Vector3(target.getX() + .5, target.getY() + .5, target.getZ() + .5), color);
        }
    }
}
