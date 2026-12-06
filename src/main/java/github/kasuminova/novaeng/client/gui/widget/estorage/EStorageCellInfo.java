package github.kasuminova.novaeng.client.gui.widget.estorage;

import github.kasuminova.mmce.client.gui.util.MousePos;
import github.kasuminova.mmce.client.gui.util.RenderPos;
import github.kasuminova.mmce.client.gui.util.RenderSize;
import github.kasuminova.mmce.client.gui.util.TextureProperties;
import github.kasuminova.mmce.client.gui.widget.MultiLineLabel;
import github.kasuminova.mmce.client.gui.widget.base.WidgetGui;
import github.kasuminova.novaeng.client.gui.widget.SizedColumn;
import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageLevel;
import github.kasuminova.novaeng.common.container.data.EStorageCellData;
import github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;


public class EStorageCellInfo extends SizedColumn {

    public static final ResourceLocation BG_TEX_RES = new ResourceLocation(Tags.MOD_ID, "textures/gui/estorage_controller_elements.png");

    public static final int CELL_BACKGROUND_TEXTURE_WIDTH = 67;
    public static final int CELL_BACKGROUND_TEXTURE_HEIGHT = 26;

    public static final TextureProperties CELL_BACKGROUND_L4 = new TextureProperties(BG_TEX_RES,
        1, 1,
        CELL_BACKGROUND_TEXTURE_WIDTH, CELL_BACKGROUND_TEXTURE_HEIGHT
    );

    public static final TextureProperties CELL_BACKGROUND_L6 = new TextureProperties(BG_TEX_RES,
        1, 28,
        CELL_BACKGROUND_TEXTURE_WIDTH, CELL_BACKGROUND_TEXTURE_HEIGHT
    );

    public static final TextureProperties CELL_BACKGROUND_L9 = new TextureProperties(BG_TEX_RES,
        1, 55,
        CELL_BACKGROUND_TEXTURE_WIDTH, CELL_BACKGROUND_TEXTURE_HEIGHT
    );

    private static final TextureProperties CELL_FRAME = new TextureProperties(BG_TEX_RES, 1, 82, 8, 26);

    protected final EStorageCellData data;
    protected TextureProperties cellBackground = TextureProperties.EMPTY;

    public EStorageCellInfo(final EStorageCellData data) {
        this.data = data;
        setWidthHeight(67, 26);
        initBackground();
        initInfo();
        setMarginDown(2);
        setUseScissor(false);
    }

    @Override
    protected void preRenderInternal(final WidgetGui widgetGui, final RenderSize renderSize, final RenderPos renderPos, final MousePos mousePos) {
        cellBackground.renderIfPresent(renderPos, widgetGui);
        CELL_FRAME.render(renderPos, widgetGui);
        super.preRenderInternal(widgetGui, renderSize, renderPos, mousePos);
    }

    protected void initBackground() {
        switch (data.level()) {
            case A -> cellBackground = CELL_BACKGROUND_L4;
            case B -> cellBackground = CELL_BACKGROUND_L6;
            case C -> cellBackground = CELL_BACKGROUND_L9;
        }
    }

    protected void initInfo() {
        DriveStorageLevel level = data.level();
        long usedTypes = data.usedTypes();
        long usedBytes = data.usedBytes();
        long maxTypes = data.totalTypes();
        long maxBytes = data.totalBytes();

        String typeName = I18n.format("gui.estorage_controller.cell_info.universal");
        String levelName = switch (level) {
            case EMPTY -> "empty";
            case A -> "L4";
            case B -> "L6";
            case C -> "L9";
        };

        getWidgets().clear();

        // Type
        addWidget(new MultiLineLabel(ObjectLists.singleton(
            I18n.format("gui.estorage_controller.cell_info.tip.0", typeName, levelName))
        ).setAutoWrap(false).setScale(.6F).setHeight(7).setMargin(10, 0, 2, 0));
        // StoredTypes / MaxTypes
        addWidget(new MultiLineLabel(ObjectLists.singleton(
            I18n.format("gui.estorage_controller.cell_info.tip.1", usedTypes, maxTypes))
        ).setAutoWrap(false).setScale(.6F).setHeight(7).setMargin(10, 0, 0, 0));
        // UsedBytes / MaxBytes
        addWidget(new MultiLineLabel(ObjectLists.singleton(
            I18n.format("gui.estorage_controller.cell_info.tip.2",
                NovaEngUtils.formatNumber(usedBytes, 1),
                NovaEngUtils.formatNumber(maxBytes, 1)
            ))
        ).setAutoWrap(false).setScale(.6F).setHeight(7).setMargin(10, 0, 0, 0));
    }

}
