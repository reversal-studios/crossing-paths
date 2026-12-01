package com.logandhillon.fptgame.networking;

import com.logandhillon.fptgame.networking.proto.LevelProto;
import com.logandhillon.fptgame.networking.proto.PlayerProto;
import com.logandhillon.logangamelib.io.PacketRegistry;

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
}