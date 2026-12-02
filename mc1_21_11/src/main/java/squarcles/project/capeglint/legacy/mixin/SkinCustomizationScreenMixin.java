package squarcles.project.capeglint.legacy.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import squarcles.project.capeglint.CapeGlintConfig;

import java.util.List;

@Mixin(SkinCustomizationScreen.class)
public abstract class SkinCustomizationScreenMixin {

    @ModifyArg(method = "addOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall(Ljava/util/List;)V"))
    private List<AbstractWidget> capeglint$addToggles(List<AbstractWidget> widgets) {
        CycleButton<Boolean> others = CycleButton.onOffBuilder(CapeGlintConfig.isOtherPlayers())
                .create(Component.translatableWithFallback("options.capeglint.otherPlayers", "Other Players"),
                        (button, value) -> CapeGlintConfig.setOtherPlayers(value));
        others.active = CapeGlintConfig.isEnabled();
        CycleButton<Boolean> cape = CycleButton.onOffBuilder(CapeGlintConfig.isEnabled())
                .create(Component.translatableWithFallback("options.capeglint.enchantedCape", "Enchanted Cape"),
                        (button, value) -> {
                            CapeGlintConfig.setEnabled(value);
                            others.active = value;
                        });
        widgets.add(cape);
        widgets.add(others);
        return widgets;
    }
}
