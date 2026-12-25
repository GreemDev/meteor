/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.commands.builtin;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.mixin.ClientPlayerEntityAccessor;
import meteordevelopment.meteorclient.systems.commands.Command;
import meteordevelopment.meteorclient.utils.misc.MeteorStarscript;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.meteordev.starscript.Script;
import net.minecraft.command.CommandSource;
import net.minecraft.network.message.ChatMessageSigner;
import net.minecraft.network.message.MessageSignature;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.Text;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;

public class SayCommand extends Command {
    public SayCommand() {
        super("say", "Sends messages in chat.");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(argument("message", StringArgumentType.greedyString())
            .executes(context -> {
                String msg = context.getArgument("message", String.class);
                Script script = MeteorStarscript.compile(msg);

                if (script != null) {
                    String message = MeteorStarscript.run(script);

                    if (message != null && mc.player != null) {
                        MessageSignature messageSignature = ((ClientPlayerEntityAccessor) mc.player)._signChatMessage(ChatMessageSigner.create(mc.player.getUuid()), Text.literal(message));
                        ClientPlayNetworkHandler networkHandler = mc.getNetworkHandler();
                        if (networkHandler != null) {
                            networkHandler.sendPacket(new ChatMessageC2SPacket(message, messageSignature, false));
                        } else {
                            error("Client network handler wasn't available.");
                        }
                    }
                }

                return SINGLE_SUCCESS;
            })
        );
    }
}
