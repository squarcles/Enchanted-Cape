package squarcles.project.capeglint.modern;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import squarcles.project.capeglint.CapeGlintConfig;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class CapeGlint {

    public static final boolean COMBINED = hasCombinedGlint();
    private static MethodHandle armorGlint;
    private static MethodHandle submitModel;
    private static boolean broken;

    private CapeGlint() {
    }

    public static boolean shouldGlint(AvatarRenderState state) {
        if (!CapeGlintConfig.isEnabled()) {
            return false;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        return CapeGlintConfig.shouldGlint(player != null && player.getId() == state.id);
    }

    public static RenderType combined(Identifier texture) {
        return RenderTypes.entitySolidGlint(texture);
    }

    public static void submitSeparate(SubmitNodeCollector collector, Model<?> model, AvatarRenderState state, PoseStack poseStack, int light) {
        if (broken) {
            return;
        }
        try {
            if (submitModel == null) {
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                Class<?> crumbling = Class.forName("net.minecraft.client.renderer.feature.ModelFeatureRenderer$CrumblingOverlay");
                armorGlint = lookup.findStatic(RenderTypes.class, "armorEntityGlint", MethodType.methodType(RenderType.class));
                submitModel = lookup.findVirtual(OrderedSubmitNodeCollector.class, "submitModel",
                        MethodType.methodType(void.class, Model.class, Object.class, PoseStack.class, RenderType.class, int.class, int.class, int.class, crumbling));
            }
            RenderType glint = (RenderType) armorGlint.invoke();
            submitModel.invoke(collector.order(1), (Model) model, (Object) state, poseStack, glint, light, OverlayTexture.NO_OVERLAY, 0, (Object) null);
        } catch (Throwable t) {
            broken = true;
        }
    }

    private static boolean hasCombinedGlint() {
        try {
            RenderTypes.class.getMethod("entitySolidGlint", Identifier.class);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
