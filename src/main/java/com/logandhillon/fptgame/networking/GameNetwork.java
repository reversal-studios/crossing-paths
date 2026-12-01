package com.logandhillon.fptgame.networking;

import com.logandhillon.logangamelib.io.PacketRegistry;

/**
 * The type of packet to send. SRV are server packets, CLT are client packets.
 *
 * @author Logan Dhillon
 */
public final class GameNetwork {
    public static final PacketRegistry<PacketType> PACKETS = new PacketRegistry<>(PacketType.class);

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