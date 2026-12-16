package com.legendwatch.tracker;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
//? if >=26.1 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
//?} else {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
*///?}

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MatchSession {
    //? if >=26.1 {
    private static ClientLevel world;
    //?} else {
    /*private static ClientWorld world;
    *///?}
    private static boolean lobby;
    private static boolean rejoinPending;
    private static boolean changedWorldAfterRejoin;
    private static Map<String, List<LegendaryInfo>> savedMatch = Map.of();

    private MatchSession() {}

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(MatchSession::update);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> disconnect());
        ClientSendMessageEvents.COMMAND.register(command -> {
            if (command.strip().equals("rejoin")) {
                updateCurrentClient();
                rejoinPending = world != null;
                changedWorldAfterRejoin = false;
            }
        });
    }

    public static boolean canTrack() {
        updateCurrentClient();
        return world != null && !lobby && !changedWorldAfterRejoin;
    }

    private static void updateCurrentClient() {
        //? if >=26.1 {
        update(Minecraft.getInstance());
        //?} else {
        /*update(MinecraftClient.getInstance());
        *///?}
    }

    //? if >=26.1 {
    private static void update(Minecraft client) {
        ClientLevel currentWorld = client.level;
        Objective sidebar = currentWorld == null ? null
                : currentWorld.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
    //?} else {
    /*private static void update(MinecraftClient client) {
        ClientWorld currentWorld = client.world;
        ScoreboardObjective sidebar = currentWorld == null ? null
                : currentWorld.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
    *///?}
        if (currentWorld == null) {
            if (world != null) {
                saveAndClear();
                world = null;
                lobby = false;
            }
            return;
        }

        if (currentWorld != world) {
            saveAndClear();
            world = currentWorld;
            lobby = false;
            changedWorldAfterRejoin = rejoinPending;
        }

        if (sidebar == null) return;

        String title = sidebar.getDisplayName().getString().toLowerCase(Locale.ROOT);
        boolean inLobby = title.contains("duels") || title.contains("hoplite royale");
        if (inLobby && !lobby) saveAndClear();
        lobby = inLobby;

        if (!lobby && changedWorldAfterRejoin) {
            CraftTracker.restore(savedMatch);
            rejoinPending = false;
            changedWorldAfterRejoin = false;
        }
    }

    private static void disconnect() {
        saveAndClear();
        world = null;
        lobby = false;
        rejoinPending = false;
        changedWorldAfterRejoin = false;
    }

    private static void saveAndClear() {
        Map<String, List<LegendaryInfo>> snapshot = CraftTracker.snapshot();
        if (!snapshot.isEmpty()) savedMatch = snapshot;
        CraftTracker.onMatchReset();
    }
}
