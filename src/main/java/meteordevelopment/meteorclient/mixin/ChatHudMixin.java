/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.mixininterface.IChatHud;
import meteordevelopment.meteorclient.systems.config.Config;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.misc.BetterChat;
import meteordevelopment.meteorclient.utils.misc.MeteorIdentifier;
import meteordevelopment.meteorclient.utils.misc.text.StringCharacterVisitor;
import net.greemdev.meteor.type.ChatLogo;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.ChatVisibility;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.regex.Pattern;

import static meteordevelopment.meteorclient.MeteorClient.mc;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin implements IChatHud {
    @Unique
    private static final Pattern METEOR_PREFIX_REGEX = Pattern.compile("^\\s{0,2}(<[0-9]{1,2}:[0-9]{1,2}>\\s)?\\[Meteor]");
    @Unique
    private static final Pattern BARITONE_PREFIX_REGEX = Pattern.compile("^\\s{0,2}(<[0-9]{1,2}:[0-9]{1,2}>\\s)?\\[Baritone]");
    @Unique
    private static final Identifier BARITONE_CHAT_ICON = new MeteorIdentifier("textures/icons/chat/baritone.png");

    @Shadow @Final private List<ChatHudLine<OrderedText>> visibleMessages;
    @Shadow private int scrolledLines;

    @Shadow protected abstract void addMessage(Text message, int messageId, int timestamp, boolean refresh);

    @Unique private boolean skipOnAddMessage;

    @Inject(at = @At("HEAD"), method = "addMessage(Lnet/minecraft/text/Text;I)V", cancellable = true)
    private void onAddMessage(Text text, int id, CallbackInfo info) {
        if (skipOnAddMessage) return;

        ReceiveMessageEvent event = MeteorClient.EVENT_BUS.post(ReceiveMessageEvent.get(text, id));

        if (event.isCancelled()) info.cancel();
        else if (event.isModified()) {
            info.cancel();

            skipOnAddMessage = true;
            addMessage(event.getMessage(), id);
            skipOnAddMessage = false;
        }
    }

    @Redirect(method = "addMessage(Lnet/minecraft/text/Text;IIZ)V", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
    private int addMessageListSizeProxy(@SuppressWarnings("rawtypes") List<ChatHudLine> list) {
        BetterChat betterChat = Modules.get().get(BetterChat.class);
        return betterChat.isLongerChat() && betterChat.getChatLength() >= 100 ? 1 : list.size();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(MatrixStack matrices, int tickDelta, CallbackInfo ci) {
        if (!Modules.get().get(BetterChat.class).displayPlayerHeads() || getChatScale() != 1.0) return;
        if (mc.options.getChatVisibility().getValue() == ChatVisibility.HIDDEN) return;
        int maxLineCount = mc.inGameHud.getChatHud().getVisibleLineCount();

        double d = mc.options.getChtOpacity().getValue() * 0.8999999761581421D + 0.10000000149011612D;
        double g = 9.0D * (mc.options.getChatLineSpacing().getValue() + 1.0D);
        double h = -8.0D * (mc.options.getChatLineSpacing().getValue() + 1.0D) + 4.0D * mc.options.getChatLineSpacing().getValue() + 8.0D;

        matrices.push();
        matrices.translate(2, -0.1f, 10);
        RenderSystem.enableBlend();
        for(int m = 0; m + this.scrolledLines < this.visibleMessages.size() && m < maxLineCount; ++m) {
            ChatHudLine<OrderedText> chatHudLine = this.visibleMessages.get(m + this.scrolledLines);
            if (chatHudLine != null) {
                int x = tickDelta - chatHudLine.getCreationTick();
                if (x < 200 || isChatFocused()) {
                    double o = isChatFocused() ? 1.0D : getMessageOpacityMultiplier(x);
                    if (o * d > 0.01D) {
                        double s = ((double)(-m) * g);
                        StringCharacterVisitor visitor = new StringCharacterVisitor();
                        chatHudLine.getText().accept(visitor);
                        drawRelevantIcon(matrices, visitor.result.toString(), (int)(s + h), (float)(o * d));
                    }
                }
            }
        }
        RenderSystem.disableBlend();
        matrices.pop();
    }

    @Override
    public void add(Text message, int messageId, int timestamp, boolean refresh) {
        addMessage(message, messageId, timestamp, refresh);
    }

    @Unique
    private boolean isChatFocused() {
        return mc.currentScreen instanceof ChatScreen;
    }

    @Shadow
    private static double getMessageOpacityMultiplier(int age) {
        throw new AssertionError();
    }

    @Shadow
    protected abstract void addMessage(Text message, int messageId);

    @Shadow
    public abstract double getChatScale();

    @Shadow
    public abstract void render(MatrixStack matrices, int tickDelta);

    @Unique
    private void render64x64(MatrixStack matrices, Identifier resource, int y, int z, float opacity) {
        RenderSystem.setShaderTexture(0, resource);
        matrices.push();
        RenderSystem.setShaderColor(1, 1, 1, opacity);
        matrices.translate(0, y, z);
        matrices.scale(0.125f, 0.125f, 1);
        DrawableHelper.drawTexture(matrices, 0, 0, 0f, 0f, 64, 64, 64, 64);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        matrices.pop();
    }

    @Unique
    private void drawRelevantIcon(MatrixStack matrices, String line, int y, float opacity) {
        ChatLogo logo = Config.get().chatLogo.get();
        if (logo.hasLogo()) {
            if (METEOR_PREFIX_REGEX.matcher(line).find()) {
                render64x64(matrices, logo.resource, y, 0, opacity);
            } else if (BARITONE_PREFIX_REGEX.matcher(line).find()) {
                render64x64(matrices, BARITONE_CHAT_ICON, y, 10, opacity);
            }
        } else {
            Identifier skin = getMessageTexture(line);
            if (skin != null) {
                RenderSystem.setShaderColor(1, 1, 1, opacity);
                RenderSystem.setShaderTexture(0, skin);
                DrawableHelper.drawTexture(matrices, 0, y, 8, 8, 8.0F, 8.0F,8, 8, 64, 64);
                DrawableHelper.drawTexture(matrices, 0, y, 8, 8, 40.0F, 8.0F,8, 8, 64, 64);
                RenderSystem.setShaderColor(1, 1, 1, 1);
            }
        }
    }

    @Unique
    private static Identifier getMessageTexture(String message) {
        if (mc.getNetworkHandler() == null) return null;
        for (String part : message.split("(§.)|[^\\w]")) {
            if (part.isBlank()) continue;
            PlayerListEntry p = mc.getNetworkHandler().getPlayerListEntry(part);
            if (p != null) {
                return p.getSkinTexture();
            }
        }
        return null;
    }
}
