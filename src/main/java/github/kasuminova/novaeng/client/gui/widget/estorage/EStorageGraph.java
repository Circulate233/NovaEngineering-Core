package github.kasuminova.novaeng.client.gui.widget.estorage;

import github.kasuminova.mmce.client.gui.util.AnimationValue;
import github.kasuminova.mmce.client.gui.widget.base.WidgetController;
import github.kasuminova.mmce.client.gui.widget.base.WidgetGui;
import github.kasuminova.mmce.client.gui.widget.container.Row;
import github.kasuminova.mmce.client.gui.widget.event.GuiEvent;
import github.kasuminova.novaeng.client.gui.GuiEStorageController;
import github.kasuminova.novaeng.client.gui.widget.estorage.event.ESGUIDataUpdateEvent;
import github.kasuminova.novaeng.common.container.data.EStorageCellData;
import github.kasuminova.novaeng.common.container.data.EStorageEnergyData;
import github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import lombok.Getter;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

@Getter
public class EStorageGraph extends Row {
    protected final GuiEStorageController controllerGUI;
    protected final EStorageGraphBar graphBar;

    public EStorageGraph(final GuiEStorageController controllerGUI) {
        this.controllerGUI = controllerGUI;
        addWidget(graphBar = new EStorageGraphBar(controllerGUI));
        WidgetController widgetController = controllerGUI.getWidgetController();
        widgetController.addWidget(new TotalGraph(this));
        widgetController.addWidget(new TypeGraph(this));
        widgetController.addWidget(new EnergyCapacityGraph(this));
        widgetController.addWidget(new EnergyUsageGraph(this));
    }

    public class TotalGraph extends Graph {

        public TotalGraph(final EStorageGraph graphParent) {
            super(graphParent,
                8, 89,
                64, 16,
                2,
                2, 239,
                64, 6,
                true, false);
            focused = true;
            graphParent.getGraphBar().setPercentage(value, false);
        }

        @Override
        public void update(final WidgetGui gui) {
            super.update(gui);
            if (!value.isAnimFinished()) {
                label.setContents(ObjectLists.singleton(
                    I18n.format("gui.estorage_controller.graph.total.percent",
                        NovaEngUtils.formatDouble(value.get() * 100, 1)))
                );
            }
        }

        @Override
        public boolean onGuiEvent(final GuiEvent event) {
            if (event instanceof ESGUIDataUpdateEvent) {
                double totalUsedBytes = 0;
                double totalMaxBytes = 0;
                final var cellDataList = controllerGUI.getCellDataList();
                for (int index = 0; index < cellDataList.size(); index++) {
                    final EStorageCellData data = cellDataList.get(index);
                    long maxBytes = data.totalBytes();
                    long usedBytes = data.usedBytes();
                    totalMaxBytes += maxBytes;
                    totalUsedBytes += usedBytes;
                }
                value.set(totalMaxBytes <= 0 ? 0 : totalUsedBytes / totalMaxBytes);
            }
            return super.onGuiEvent(event);
        }
    }

    public class TypeGraph extends Graph {

        protected final AnimationValue totalUsedTypes = AnimationValue.ofFinished(0, 500, .25, .1, .25, 1);
        protected final AnimationValue totalMaxTypes = AnimationValue.ofFinished(0, 500, .25, .1, .25, 1);

        public TypeGraph(final EStorageGraph graphParent) {
            super(graphParent,
                82, 29,
                59, 16,
                1,
                1, 197,
                59, 6,
                false, false);
        }

        @Override
        public void update(final WidgetGui gui) {
            super.update(gui);
            if (!totalUsedTypes.isAnimFinished() || !totalMaxTypes.isAnimFinished() || !value.isAnimFinished()) {
                label.setContents(ObjectLists.singleton(
                    I18n.format("gui.estorage_controller.graph.types",
                        NovaEngUtils.formatNumber((long) totalUsedTypes.get(), 1),
                        NovaEngUtils.formatNumber((long) totalMaxTypes.get(), 1)
                    ))
                );
            }
        }

        @Override
        public boolean onGuiEvent(final GuiEvent event) {
            if (event instanceof ESGUIDataUpdateEvent) {
                long totalUsedTypes = 0;
                long totalMaxTypes = 0;
                final var cellDataList = controllerGUI.getCellDataList();
                for (int index = 0; index < cellDataList.size(); index++) {
                    final EStorageCellData data = cellDataList.get(index);
                    totalUsedTypes += data.usedTypes();
                    totalMaxTypes += data.totalTypes();
                }
                this.totalUsedTypes.set(totalUsedTypes);
                this.totalMaxTypes.set(totalMaxTypes);
                value.set(totalMaxTypes <= 0 ? 0 : (double) totalUsedTypes / totalMaxTypes);
            }
            return super.onGuiEvent(event);
        }
    }

    public class EnergyUsageGraph extends Graph {

        protected final AnimationValue energyConsumePerTick = AnimationValue.ofFinished(0, 500, .25, .1, .25, 1);

        public EnergyUsageGraph(final EStorageGraph graphParent) {
            super(graphParent,
                83, 80,
                61, 16,
                1,
                1, 211,
                61, 6,
                false, false);
        }

        @Override
        public void update(final WidgetGui gui) {
            super.update(gui);
            if (!value.isAnimFinished()) {
                label.setContents(ObjectLists.singleton(
                    I18n.format("gui.estorage_controller.graph.energy_usage",
                        NovaEngUtils.formatNumber((long) energyConsumePerTick.get())))
                );
            }
        }

        @Override
        public boolean onGuiEvent(final GuiEvent event) {
            if (event instanceof ESGUIDataUpdateEvent) {
                EStorageEnergyData energyData = controllerGUI.getEnergyData();
                if (energyData != null) {
                    if (energyData.energyStored() > 0) {
                        value.set(energyData.energyConsumePerTick() / energyData.energyStored());
                    } else {
                        value.set(0);
                    }
                    this.energyConsumePerTick.set(energyData.energyConsumePerTick());
                }
            }
            return super.onGuiEvent(event);
        }
    }

    public class EnergyCapacityGraph extends Graph {
        protected final AnimationValue energyStored = AnimationValue.ofFinished(0, 500, .25, .1, .25, 1);
        protected final AnimationValue maxEnergyStore = AnimationValue.ofFinished(0, 500, .25, .1, .25, 1);
        protected boolean shiftDown = false;

        public EnergyCapacityGraph(final EStorageGraph graphParent) {
            super(graphParent,
                83, 97,
                60, 16,
                1,
                1, 218,
                60, 6,
                false, true);
        }

        @Override
        public void update(final WidgetGui gui) {
            super.update(gui);
            if (value.isAnimFinished()
                && (!shiftDown || Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))
                && ((shiftDown || !Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) && !Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))) {
                return;
            }
            shiftDown = GuiScreen.isShiftKeyDown();
            if (shiftDown) {
                label.setContents(ObjectLists.singleton(
                    I18n.format("gui.estorage_controller.graph.energy_stored",
                        NovaEngUtils.formatNumber((long) energyStored.get()),
                        NovaEngUtils.formatNumber((long) maxEnergyStore.get()))
                ));
            } else {
                label.setContents(ObjectLists.singleton(
                    I18n.format("gui.estorage_controller.graph.energy_stored.percent",
                        NovaEngUtils.formatDouble(value.get() * 100, 1)))
                );
            }
        }

        @Override
        public boolean onGuiEvent(final GuiEvent event) {
            if (event instanceof ESGUIDataUpdateEvent) {
                EStorageEnergyData energyData = controllerGUI.getEnergyData();
                if (energyData != null) {
                    value.set(energyData.maxEnergyStore() > 0 ? energyData.energyStored() / energyData.maxEnergyStore() : 0);
                    energyStored.set(energyData.energyStored());
                    maxEnergyStore.set(energyData.maxEnergyStore());
                }
            }
            return super.onGuiEvent(event);
        }
    }
}
