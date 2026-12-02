package com.logandhillon.fptgame.networking;

import com.logandhillon.fptgame.GameHandler;
import com.logandhillon.fptgame.networking.proto.LevelProto;
import com.logandhillon.fptgame.networking.proto.PlayerProto;
import com.logandhillon.fptgame.scene.DynamicLevelScene;
import com.logandhillon.fptgame.scene.LevelScene;
import com.logandhillon.logangamelib.api.platform.Dispatcher;
import com.logandhillon.logangamelib.io.FramedPacket;
import com.logandhillon.logangamelib.io.PacketRegistry;

import java.util.Optional;
import java.util.Queue;

/**
 *
 *
 * @author Logan Dhillon
 */
public final class GameNetwork {
    private static final ProtoCodec<PlayerProto.PlayerMovementData> MOVEMENT_CODEC =
            new ProtoCodec<>(PlayerProto.PlayerMovementData.parser());

    public static final PacketRegistry<PacketType> PACKETS = new PacketRegistry<>(PacketType.class)
            // server codecs
            .setCodec(PacketType.SRV_UPDATE_PLAYERLIST, new ProtoCodec<>(PlayerProto.Lobby.parser()))
            .setCodec(PacketType.SRV_GAME_STARTING, new ProtoCodec<>(LevelProto.LevelData.parser()))
            // client codecs
            .setCodec(PacketType.CLT_REQ_CONN, new ProtoCodec<>(PlayerProto.PlayerData.parser()))
            // common codecs
            .setCodec(PacketType.COM_JUMP, MOVEMENT_CODEC)
            .setCodec(PacketType.COM_MOVE_L, MOVEMENT_CODEC)
            .setCodec(PacketType.COM_MOVE_R, MOVEMENT_CODEC)
            .setCodec(PacketType.COM_STOP_MOVING, MOVEMENT_CODEC);

    /**
     * The type of packet to send. {@code SRV} are server packets, {@code CLT} are client packets, and {@code COM} are
     * common packets, used by both.
     */
    public enum PacketType {
        // server-side types
        SRV_UPDATE_PLAYERLIST, SRV_DENY_CONN__FULL, SRV_DENY_CONN__USERNAME_TAKEN, // used for managing connections
        SRV_GAME_STARTING, // announces that the game is starting
        SRV_UNEXPECTED, // generic error for if the server wasn't expecting something (e.g. not ready for a request)
        SRV_SHUTDOWN,

        // client-side types
        CLT_REQ_CONN, // used to request registration upon joining a server
        CLT_DISCONNECT,

        COM_JUMP,
        COM_MOVE_L,
        COM_MOVE_R,
        COM_STOP_MOVING,
        COM_PRESS_BUTTON
    }

    /**
     * Process an incoming common packet: one that does the same thing on the server or client.
     *
     * @param packet          incoming packet
     * @param queuedMovements queue of movement packets
     * @param uiDispatcher    dispatcher to send to UI
     * @param game            game handler
     */
    static void handleCommonPacket(FramedPacket<PacketType> packet, Queue<PacketType> queuedMovements,
                                   Dispatcher uiDispatcher, GameHandler game) {
        switch (packet.type()) {
            // if peer is trying to move, add instruction to queue
            case COM_JUMP, COM_MOVE_L, COM_MOVE_R, COM_STOP_MOVING -> {
                queuedMovements.add(packet.type());

                // JUMP packets don't contain movement data
                if (packet.type() == PacketType.COM_JUMP) return;

                // sync other's movement
                uiDispatcher.execute(() -> {
                    Optional<DynamicLevelScene> level = game.getActiveScene(DynamicLevelScene.class);
                    if (level.isEmpty()) return; // no active level, nothing to do
                    level.get().syncMovement(PACKETS.decode(packet));
                });
            }
            case COM_PRESS_BUTTON -> uiDispatcher.execute(() -> {
                Optional<LevelScene> level = game.getActiveScene(LevelScene.class);
                if (level.isEmpty()) return; // no active level, nothing to do
                level.get().onButtonPressed();
            });
        }
    }
}