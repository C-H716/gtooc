package com.gtooc.common.machine.multiblock.part;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IDistinctPart;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.part.WorkableTieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableContentHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Circuits;
import com.gregtechceu.gtceu.api.recipe.content.KeyIngredient;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.api.recipe.handler.PlanScratch;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.gto.recipesearch.IntLongMap;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 基于 gtotweak 移植的 GTL-Enhancedcore 电路编码仓。
 * 派生实现及纹理遵循 LGPL-3.0，许可见 META-INF/LICENSE-GTL-Enhancedcore.txt。
 */
public final class CircuitEncoderHatchMachine extends WorkableTieredIOPartMachine implements IDistinctPart {
    private static final int CIRCUIT_COUNT = IntCircuitBehaviour.CIRCUIT_MAX + 1;
    private static final long ALL_CIRCUITS = (1L << CIRCUIT_COUNT) - 1;
    private static final String GUI_KEY = "gtooc.circuit_encoder.gui.";

    @SaveToDisk
    @SyncToClient
    private long selectedCircuits = ALL_CIRCUITS;

    @SaveToDisk
    @SyncToClient
    private boolean distinct;

    private final CircuitRecipeHandler circuitHandler;

    public CircuitEncoderHatchMachine(MetaMachineBlockEntity holder) {
        super(holder, GTValues.ULV, IO.IN);
        circuitHandler = new CircuitRecipeHandler();
    }

    @Override
    public boolean isDistinct() {
        return distinct;
    }

    @Override
    public void setDistinct(boolean distinct) {
        if (this.distinct == distinct) return;

        this.distinct = distinct;
        RecipeHandlerUnit unit = getHandlerUnit();
        if (unit != RecipeHandlerUnit.NO_DATA) {
            unit.setDistinctAndNotify(distinct);
        }
        onChanged();
        markFieldsForSync("distinct");
        requestSync();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (getLevel() instanceof ServerLevel) {
            RecipeHandlerUnit unit = getHandlerUnit();
            if (unit != RecipeHandlerUnit.NO_DATA) {
                unit.setDistinct(distinct);
            }
        }
    }

    private boolean isSelected(int configuration) {
        return configuration >= 0 && configuration < CIRCUIT_COUNT
                && (selectedCircuits & (1L << configuration)) != 0;
    }

    private void setSelection(long selection) {
        if (selectedCircuits == selection) return;

        selectedCircuits = selection;
        circuitHandler.onContentsChanged();
        markFieldsForSync("selectedCircuits");
        requestSync();
        for (IMultiController controller : getControllers()) {
            if (controller instanceof IRecipeLogicMachine recipeMachine) {
                var logic = recipeMachine.getRecipeLogic();
                logic.markLastRecipeDirty();
                logic.updateTickSubscription();
            }
        }
    }

    @Override
    public Widget createUIWidget() {
        ButtonWidget[] buttons = new ButtonWidget[CIRCUIT_COUNT];
        WidgetGroup group = new WidgetGroup(0, 0, 184, 108) {
            private long renderedSelection = -1;

            @Override
            public void updateScreen() {
                super.updateScreen();
                if (renderedSelection == selectedCircuits) return;

                renderedSelection = selectedCircuits;
                for (int configuration = 0; configuration < buttons.length; configuration++) {
                    buttons[configuration].setButtonTexture(circuitTexture(configuration));
                }
            }
        };
        group.setBackground(GuiTextures.BACKGROUND);
        group.addWidget(new LabelWidget(10, 9, Component.translatable(GUI_KEY + "title")));
        group.addWidget(selectionButton(group, 96, "select_all", ALL_CIRCUITS));
        group.addWidget(selectionButton(group, 136, "clear_all", 0));

        for (int configuration = 0; configuration < buttons.length; configuration++) {
            int index = configuration;
            buttons[index] = new ButtonWidget(10 + 18 * (index % 9), 26 + 18 * (index / 9),
                    18, 18, IGuiTexture.EMPTY, click -> {
                        if (!click.isRemote && canEdit(group.getGui())) {
                            setSelection((selectedCircuits ^ (1L << index)) & ALL_CIRCUITS);
                        }
                    });
            buttons[index].setHoverTooltips(Component.translatable(GUI_KEY + "configuration", index));
            group.addWidget(buttons[index]);
        }
        return group;
    }

    private ButtonWidget selectionButton(WidgetGroup group, int x, String label, long selection) {
        return new ButtonWidget(x, 7, 38, 14,
                new GuiTextureGroup(GuiTextures.BUTTON, new TextTexture(GUI_KEY + label)), click -> {
                    if (!click.isRemote && canEdit(group.getGui())) {
                        setSelection(selection);
                    }
                });
    }

    private boolean canEdit(ModularUI gui) {
        if (gui == null || !(gui.entityPlayer instanceof ServerPlayer player)
                || !(getLevel() instanceof ServerLevel level) || player.level() != level
                || !player.isAlive() || player.isSpectator()
                || player.containerMenu != gui.getModularUIContainer()) {
            return false;
        }
        BlockPos pos = getPos();
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64
                && level.hasChunkAt(pos) && level.mayInteract(player, pos)
                && level.getBlockEntity(pos) == getHolder();
    }

    private IGuiTexture circuitTexture(int configuration) {
        IGuiTexture icon = new ItemStackTexture(IntCircuitBehaviour.stack(configuration)).scale(0.888f);
        if (isSelected(configuration)) {
            return new GuiTextureGroup(GuiTextures.SLOT, icon);
        }
        return new GuiTextureGroup(GuiTextures.SLOT, icon, new ColorRectTexture(0x99000000));
    }

    private final class CircuitRecipeHandler extends NotifiableContentHandler {
        private CircuitRecipeHandler() {
            super(CircuitEncoderHatchMachine.this, IO.IN);
        }

        @Override
        public boolean handlesItems() {
            return true;
        }

        @Override
        protected boolean updateEmpty() {
            return (selectedCircuits & ALL_CIRCUITS) == 0;
        }

        @Override
        protected void fillSearchMap(GTRecipeType type, IntLongMap map) {
            for (int configuration = 0; configuration < CIRCUIT_COUNT; configuration++) {
                if (isSelected(configuration)) {
                    type.convertKey(Circuits.key(configuration), 1, map);
                }
            }
        }

        @Override
        public long available(AEKeyType type, KeyIngredient ingredient) {
            if (type != AEKeyTypes.ITEMS) return 0;

            int configuration = ingredient.circuitConfiguration();
            if (configuration < 0 && ingredient.key() instanceof AEItemKey item) {
                configuration = Circuits.configOf(item);
            }
            return isSelected(configuration) ? Long.MAX_VALUE : 0;
        }

        @Override
        public long reserveInput(PlanScratch scratch, int handlerIndex, AEKeyType type, int ingredientIndex,
                                 KeyIngredient ingredient, long amount, boolean consume) {
            // 编程电路仅参与配方规划，不生成库存记录或扣减操作。
            return available(type, ingredient) > 0 ? amount : 0;
        }
    }
}
