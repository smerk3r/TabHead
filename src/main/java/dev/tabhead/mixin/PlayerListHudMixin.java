package dev.tabhead.mixin;

import dev.tabhead.TabHeadClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds the matching network skin immediately before each rendered player name. */
@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
    @Unique
    private static final ThreadLocal<PlayerListEntry> TABHEAD$CURRENT_ENTRY = new ThreadLocal<>();

    @Inject(method = "getPlayerName", at = @At("RETURN"))
    private void tabhead$captureEntry(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        TABHEAD$CURRENT_ENTRY.set(entry);
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V"
            ),
            require = 0
    )
    private void tabhead$drawTextWithHead(DrawContext context, TextRenderer renderer, Text text,
                                          int x, int y, int color, boolean shadow) {
        PlayerListEntry entry = TABHEAD$CURRENT_ENTRY.get();
        if (entry != null) {
            try {
                PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x, y - 1, 8);
                context.drawText(renderer, text, x + 10, y, color, shadow);
            } catch (RuntimeException exception) {
                TabHeadClient.LOGGER.debug("Could not draw TAB head for {}", entry.getProfile().getName(), exception);
                context.drawText(renderer, text, x, y, color, shadow);
            } finally {
                TABHEAD$CURRENT_ENTRY.remove();
            }
        } else {
            context.drawText(renderer, text, x, y, color, shadow);
        }
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;IIIZ)V"
            ),
            require = 0
    )
    private void tabhead$drawOrderedTextWithHead(DrawContext context, TextRenderer renderer, OrderedText text,
                                                 int x, int y, int color, boolean shadow) {
        PlayerListEntry entry = TABHEAD$CURRENT_ENTRY.get();
        if (entry != null) {
            try {
                PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x, y - 1, 8);
                context.drawText(renderer, text, x + 10, y, color, shadow);
            } catch (RuntimeException exception) {
                TabHeadClient.LOGGER.debug("Could not draw TAB head", exception);
                context.drawText(renderer, text, x, y, color, shadow);
            } finally {
                TABHEAD$CURRENT_ENTRY.remove();
            }
        } else {
            context.drawText(renderer, text, x, y, color, shadow);
        }
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)V"
            ),
            require = 0
    )
    private void tabhead$drawShadowTextWithHead(DrawContext context, TextRenderer renderer, Text text,
                                                int x, int y, int color) {
        PlayerListEntry entry = TABHEAD$CURRENT_ENTRY.get();
        if (entry != null) {
            try {
                PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x, y - 1, 8);
                context.drawTextWithShadow(renderer, text, x + 10, y, color);
            } catch (RuntimeException exception) {
                TabHeadClient.LOGGER.debug("Could not draw TAB head", exception);
                context.drawTextWithShadow(renderer, text, x, y, color);
            } finally {
                TABHEAD$CURRENT_ENTRY.remove();
            }
        } else {
            context.drawTextWithShadow(renderer, text, x, y, color);
        }
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)V"
            ),
            require = 0
    )
    private void tabhead$drawShadowOrderedTextWithHead(DrawContext context, TextRenderer renderer, OrderedText text,
                                                       int x, int y, int color) {
        PlayerListEntry entry = TABHEAD$CURRENT_ENTRY.get();
        if (entry != null) {
            try {
                PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x, y - 1, 8);
                context.drawTextWithShadow(renderer, text, x + 10, y, color);
            } catch (RuntimeException exception) {
                TabHeadClient.LOGGER.debug("Could not draw TAB head", exception);
                context.drawTextWithShadow(renderer, text, x, y, color);
            } finally {
                TABHEAD$CURRENT_ENTRY.remove();
            }
        } else {
            context.drawTextWithShadow(renderer, text, x, y, color);
        }
    }
}
