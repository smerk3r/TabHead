package dev.tabhead.mixin;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Draws each player's actual network skin next to their name in the vanilla TAB list.
 *
 * The old ThreadLocal approach was unreliable: getPlayerName can be called while
 * the HUD measures row widths, before the name is actually drawn. Keep a lookup
 * by the exact rendered name for the duration of one TAB render instead.
 */
@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
    @Unique
    private static final Map<String, PlayerListEntry> TABHEAD$ENTRIES_BY_NAME = new ConcurrentHashMap<>();

    @Inject(method = "render", at = @At("HEAD"))
    private void tabhead$beginRender(DrawContext context, int scaledWindowWidth, Scoreboard scoreboard,
                                     @Nullable ScoreboardObjective objective, CallbackInfo ci) {
        TABHEAD$ENTRIES_BY_NAME.clear();
    }

    @Inject(method = "getPlayerName", at = @At("RETURN"))
    private void tabhead$rememberEntry(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        Text renderedName = cir.getReturnValue();
        if (renderedName != null) {
            TABHEAD$ENTRIES_BY_NAME.put(renderedName.getString(), entry);
        }
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V"
            ),
            require = 0
    )
    private void tabhead$drawNameWithHead(DrawContext context, TextRenderer renderer, Text text,
                                          int x, int y, int color, boolean shadow) {
        PlayerListEntry entry = TABHEAD$ENTRIES_BY_NAME.get(text.getString());
        if (entry == null) {
            context.drawText(renderer, text, x, y, color, shadow);
            return;
        }

        PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x, y - 1, 8);
        context.drawText(renderer, text, x + 10, y, color, shadow);
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)V"
            ),
            require = 0
    )
    private void tabhead$drawShadowNameWithHead(DrawContext context, TextRenderer renderer, Text text,
                                                int x, int y, int color) {
        PlayerListEntry entry = TABHEAD$ENTRIES_BY_NAME.get(text.getString());
        if (entry == null) {
            context.drawTextWithShadow(renderer, text, x, y, color);
            return;
        }

        PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x, y - 1, 8);
        context.drawTextWithShadow(renderer, text, x + 10, y, color);
    }
}
