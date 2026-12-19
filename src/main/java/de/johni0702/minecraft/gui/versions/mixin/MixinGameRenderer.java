//#if FABRIC>=1
package de.johni0702.minecraft.gui.versions.mixin;

import de.johni0702.minecraft.gui.versions.callbacks.PostRenderScreenCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC >= 26.2
//$$ import net.minecraft.client.gui.Gui;
//#else
import net.minecraft.client.render.GameRenderer;
//#endif

//#if MC>=12100
//$$ import net.minecraft.client.render.RenderTickCounter;
//#endif

//#if MC>=12000
//$$ import net.minecraft.client.gui.DrawContext;
//#else
import net.minecraft.client.util.math.MatrixStack;
//#endif

//#if MC >= 26.2
//$$ @Mixin(Gui.class)
//#else
@Mixin(GameRenderer.class)
//#endif
public class MixinGameRenderer {
    //#if MC >= 26.2
    //$$ private static final String EXTRACT_GUI = "extractRenderState";
    //#elseif MC >= 26.1
    //$$ private static final String EXTRACT_GUI = "extractGui";
    //#else
    private static final String EXTRACT_GUI = "render";
    //#endif

    //#if MC>=12000
    //#if MC>=26.4
    //$$ private static final String RENDER = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V";
    //#else
    //$$ private static final String RENDER = "Lnet/minecraft/client/gui/screen/Screen;renderWithTooltip(Lnet/minecraft/client/gui/DrawContext;IIF)V";
    //#endif
    //#elseif MC>=11903
    //$$ private static final String RENDER = "Lnet/minecraft/client/gui/screen/Screen;renderWithTooltip(Lnet/minecraft/client/util/math/MatrixStack;IIF)V";
    //#elseif MC>=11600
    private static final String RENDER = "Lnet/minecraft/client/gui/screen/Screen;render(Lnet/minecraft/client/util/math/MatrixStack;IIF)V";
    //#else
    //$$ private static final String RENDER = "Lnet/minecraft/client/gui/screen/Screen;render(IIF)V";
    //#endif

    //#if MC>=11600
    @Unique
    //#if MC>=12000
    //$$ private DrawContext context;
    //#else
    private MatrixStack context;
    //#endif

    @ModifyArg(method = EXTRACT_GUI, at = @At(value = "INVOKE", target = RENDER))
    //#if MC>=12000
    //$$ private DrawContext captureContext(DrawContext context) {
    //#else
    private MatrixStack captureContext(MatrixStack context) {
    //#endif
        this.context = context;
        return context;
    }
    //#endif

    @Inject(method = EXTRACT_GUI, at = @At(value = "INVOKE", target = RENDER, shift = At.Shift.AFTER))
    private void postRenderScreen(
            //#if MC>=12100
            //$$ RenderTickCounter tickCounter,
            //#else
            float partialTicks, long nanoTime,
            //#endif
            boolean renderWorld,
            //#if MC >= 26.1
            //$$ boolean resourcesLoaded,
            //#endif
            CallbackInfo ci
    ) {
        //#if MC>=12100
        //$$ float partialTicks = tickCounter.getTickDelta(true);
        //#endif
        //#if MC<11600
        //$$ MatrixStack context = new MatrixStack();
        //#endif
        PostRenderScreenCallback.EVENT.invoker().postRenderScreen(context, partialTicks);
    }
}
//#endif
