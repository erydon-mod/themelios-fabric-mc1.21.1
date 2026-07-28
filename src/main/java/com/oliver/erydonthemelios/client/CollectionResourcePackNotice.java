package com.oliver.erydonthemelios.client;

import com.oliver.erydonthemelios.client.texturealias.CollectionResourcePackCompatibility;
import com.oliver.erydonthemelios.client.texturealias.FamilyTextureAliasCoordinator;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Shows one concise link when no current optional ERYDON Collection pack is
 * active. Family leader election prevents duplicates in combined installs.
 */
public final class CollectionResourcePackNotice {
    private static final String COLLECTION_URL = "https://modrinth.com/user/ERYDON";
    private static final AtomicBoolean SHOWN_THIS_LAUNCH = new AtomicBoolean();

    private CollectionResourcePackNotice() {
    }

    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                client.execute(() -> showIfNeeded(client)));
    }

    private static void showIfNeeded(MinecraftClient client) {
        if (!FamilyTextureAliasCoordinator.isLeader()
                || client.player == null
                || client.getResourceManager()
                .getResource(CollectionResourcePackCompatibility.COLLECTION_MARKER_ID)
                .isPresent()
                || !SHOWN_THIS_LAUNCH.compareAndSet(false, true)) {
            return;
        }

        MutableText link = Text.translatable("message.erydon_family.resource_packs.link")
                .formatted(Formatting.AQUA, Formatting.UNDERLINE)
                .styled(style -> style
                        .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, COLLECTION_URL))
                        .withHoverEvent(new HoverEvent(
                                HoverEvent.Action.SHOW_TEXT,
                                Text.translatable("message.erydon_family.resource_packs.open_link")
                        )));
        MutableText message = Text.literal("[ERYDON] ")
                .formatted(Formatting.GOLD, Formatting.BOLD)
                .append(Text.translatable(
                        "message.erydon_family.resource_packs.notice",
                        link
                ).formatted(Formatting.YELLOW));
        client.player.sendMessage(message, false);
    }
}
