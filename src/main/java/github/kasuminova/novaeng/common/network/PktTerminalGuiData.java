package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.hypernet.old.ComputationCenter;
import github.kasuminova.novaeng.common.hypernet.old.Database;
import github.kasuminova.novaeng.common.hypernet.old.HyperNetTerminal;
import github.kasuminova.novaeng.common.hypernet.old.research.ResearchCognitionData;
import github.kasuminova.novaeng.common.hypernet.old.research.ResearchStation;
import github.kasuminova.novaeng.common.hypernet.old.research.ResearchStationType;
import github.kasuminova.novaeng.common.registry.RegistryHyperNet;
import github.kasuminova.novaeng.common.tile.TileHyperNetTerminal;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public class PktTerminalGuiData extends ClientboundPacket {
    // Client Only Cache Data
    private static final List<ResearchCognitionData> UNLOCKED_DATA = new ObjectArrayList<>();
    private static final Object2DoubleOpenHashMap<ResearchCognitionData> RESEARCHING_DATA = new Object2DoubleOpenHashMap<>();
    private static final List<Database.Status> DATABASES = new ObjectArrayList<>();
    @Getter
    private static ResearchStationType researchStationType = null;

    private NBTTagCompound tag;

    // Server Only
    private TileHyperNetTerminal terminal = null;

    public PktTerminalGuiData() {

    }

    public PktTerminalGuiData(TileHyperNetTerminal terminal) {
        this.terminal = terminal;
    }

    public static List<ResearchCognitionData> getUnlockedData() {
        return UNLOCKED_DATA;
    }

    public static Object2DoubleOpenHashMap<ResearchCognitionData> getResearchingData() {
        return RESEARCHING_DATA;
    }

    public static List<Database.Status> getDatabases() {
        return DATABASES;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        if (this.tag == null) return;
        UNLOCKED_DATA.clear();
        RESEARCHING_DATA.clear();
        DATABASES.clear();

        NBTTagCompound tag = this.tag;

        NBTTagList unlocked = tag.getTagList("unlockedData", Constants.NBT.TAG_STRING);
        for (int i = 0; i < unlocked.tagCount(); i++) {
            var research = RegistryHyperNet.getResearchCognitionData(unlocked.getStringTagAt(i));
            if (research != null) UNLOCKED_DATA.add(research);
        }

        NBTTagList researching = tag.getTagList("researchingData", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < researching.tagCount(); i++) {
            var tagAt = researching.getCompoundTagAt(i);
            String researchName = tagAt.getString("researchName");
            ResearchCognitionData data = RegistryHyperNet.getResearchCognitionData(researchName);
            if (data == null) {
                continue;
            }
            double p = tagAt.getDouble("progress");
            if (p > 0.1D && p < data.getRequiredPoints()) {
                RESEARCHING_DATA.put(data, p);
            }
        }

        NBTTagList databases = tag.getTagList("databases", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < databases.tagCount(); i++) {
            var status = Database.Status.readFromNBT(databases.getCompoundTagAt(i));
            if (status != null) DATABASES.add(status);
        }

        researchStationType = RegistryHyperNet.getResearchStationType(tag.getString("researchStationType"));
    }

    @Override
    protected void read(final ByteBuf buf) {
        tag = ByteBufUtils.readTag(buf);
    }

    @Override
    protected void write(final ByteBuf buf) {
        NBTTagCompound tag = new NBTTagCompound();

        HyperNetTerminal node = terminal.getNodeProxy();
        ComputationCenter center = node.getCenter();
        if (!node.isConnected() || center == null) {
            ByteBufUtils.writeTag(buf, tag);
            return;
        }

        Collection<Database> databases = new ObjectArrayList<>();
        for (Database database : center.getNode(Database.class))
            if (database.isWorking()) databases.add(database);

        Set<ResearchCognitionData> researchCognition = new ObjectOpenHashSet<>();
        for (Database database : databases) researchCognition.addAll(database.getStoredResearchCognition());

        NBTTagList unlocked = new NBTTagList();
        for (ResearchCognitionData data : researchCognition)
            unlocked.appendTag(new NBTTagString(data.getResearchName()));
        tag.setTag("unlockedData", unlocked);

        NBTTagList databasesTag = new NBTTagList();
        Object2DoubleOpenHashMap<String> researchingData = new Object2DoubleOpenHashMap<>();
        databases.forEach(database -> {
            databasesTag.appendTag(database.createStatus().writeToNBT());
            database.getAllResearchingCognition().forEach((research, progress) -> {
                String researchName = research.getResearchName();
                // 如有重复进度，取最大值。
                Double value = researchingData.computeIfPresent(researchName, (_k, v) -> v > progress ? v : progress);
                if (value == null) {
                    researchingData.put(researchName, progress);
                }
            });
        });
        tag.setTag("databases", databasesTag);

        NBTTagList researching = new NBTTagList();
        researchingData.forEach((key, value) -> {
            NBTTagCompound research = new NBTTagCompound();
            research.setString("researchName", key);
            research.setDouble("progress", value);
            researching.appendTag(research);
        });
        tag.setTag("researchingData", researching);

        Collection<ResearchStation> researchStations = center.getNode(ResearchStation.class);
        if (!researchStations.isEmpty()) {
            // 一个网络最多只能有一个研究站。
            ResearchStation station = researchStations.iterator().next();
            ResearchStationType type = station.getType();
            tag.setString("researchStationType", type.getTypeName());
        }

        ByteBufUtils.writeTag(buf, tag);
    }

}
