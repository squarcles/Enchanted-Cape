package squarcles.project.capeglint;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public abstract class VersionMixinPlugin implements IMixinConfigPlugin {

    private final boolean legacy;

    protected VersionMixinPlugin(boolean legacy) {
        this.legacy = legacy;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return CapeGlintConfig.isLegacyMinecraft() == this.legacy ? List.of("CapeLayerMixin", "SkinCustomizationScreenMixin") : List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    public static final class Legacy extends VersionMixinPlugin {
        public Legacy() {
            super(true);
        }
    }

    public static final class Modern extends VersionMixinPlugin {
        public Modern() {
            super(false);
        }
    }
}
