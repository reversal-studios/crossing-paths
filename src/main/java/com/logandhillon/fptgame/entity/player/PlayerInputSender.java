package com.logandhillon.fptgame.entity.player;

import com.logandhillon.fptgame.GameHandler;
import com.logandhillon.fptgame.networking.GameClient;
import com.logandhillon.fptgame.networking.GameNetwork.PacketType;
import com.logandhillon.fptgame.networking.GameServer;
import com.logandhillon.fptgame.networking.proto.PlayerProto;
import lombok.NonNull;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.jspecify.annotations.Nullable;

/**
 * Network player movement listener, which listens for movements and uses an abstract {@link Communicator} to send them
 * over the network to the correct recipient.
 *
 * @author Logan Dhillon
 */
public class PlayerInputSender {
    private static final Logger LOG = LoggerContext.getContext().getLogger(PlayerInputSender.class);

    private final Communicator communicator;

    /**
     * Creates a new input sender based on the {@link GameHandler.NetworkRole} available in the {@link GameHandler}
     *
     * @throws IllegalStateException if game handler is not assigned client nor server responsibility
     * @see GameServer#sendToClient
     * @see GameClient#sendToServer
     */
    public PlayerInputSender() {
        if (GameHandler.getNetworkRole() == GameHandler.NetworkRole.SERVER) {
            LOG.info("Creating communicator as server");
            this.communicator = GameHandler.getServer()::sendToClient;
        } else if (GameHandler.getNetworkRole() == GameHandler.NetworkRole.CLIENT) {
            LOG.info("Creating communicator as client");
            this.communicator = GameHandler.getClient()::sendToServer;
        } else {
            throw new IllegalStateException(
                    "GameHandler is neither SERVER nor CLIENT, cannot create PlayerInputSender");
        }
    }

    /**
     * Sends a jump packet to the {@link Communicator}
     */
    public void onJump() {
        communicator.send(PacketType.COM_JUMP, null);
    }

    /**
     * Sends movement packets to the {@link Communicator}, which contain the direction (as the packet type) and the
     * {@link com.logandhillon.fptgame.networking.proto.PlayerProto.PlayerMovementData} (positions, velocities, etc.)
     */
    public void onMove(int direction, float x, float y, float vx, float vy) {
        communicator.send(
                switch (direction) {
                    case -1 -> PacketType.COM_MOVE_L;
                    case 0 -> PacketType.COM_STOP_MOVING;
                    case 1 -> PacketType.COM_MOVE_R;
                    default -> throw new IllegalStateException("Illegal direction: " + direction);
                }, PlayerProto.PlayerMovementData.newBuilder()
                                                 .setX(x).setY(y)
                                                 .setVx(vx).setVy(vy)
                                                 .build());
    }

    /**
     * Called when the player INTERACTS with a {@link com.logandhillon.fptgame.entity.game.LevelButtonEntity}; sends the
     * packet over the {@link Communicator}
     */
    public void onButtonPressed() {
        communicator.send(PacketType.COM_PRESS_BUTTON, null);
    }

    /**
     * An interface that handles communication with an anonymous party, such as a {@link GameClient} or
     * {@link GameServer}. This interface is expected to ensure the packet is sent to the recipient.
     */
    private interface Communicator {
        /**
         * Sends a packet to the connected party.
         *
         * @param type type of network packet
         * @param data data to include in packet, can be null
         * @param <T>  type of data to send
         */
        <T> void send(@NonNull PacketType type, @Nullable T data);
    }
}
