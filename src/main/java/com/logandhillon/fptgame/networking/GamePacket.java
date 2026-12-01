package com.logandhillon.fptgame.networking;

import com.google.protobuf.Message;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;

import java.nio.charset.StandardCharsets;

/**
 * A packet to send between the server or client that contains game-related networking data.
 *
 * @param type    the {@link T} of packet to send
 * @param payload the raw content of the packet
 *
 * @author Logan Dhillon
 */
public record GamePacket<T extends Enum<T>>(T type, byte[] payload) {
    private static final Logger LOG = LoggerContext.getContext().getLogger(GamePacket.class);

    /**
     * Creates a packet with a null payload.
     *
     * @param type the type of packet to send.
     */
    public GamePacket(T type) {
        this(type, new byte[0]);
    }

    @Deprecated
    public GamePacket(T type, String payload) {
        this(type, payload.getBytes(StandardCharsets.UTF_8));
    }

    public GamePacket(T type, Message proto) {
        this(type, proto.toByteArray());
    }

    /**
     * Turns this packet into a length-prefixed byte array that can be sent.
     * <p>
     * Format: [4-byte payload length][1-byte type][payload bytes]
     *
     * @return the serialized byte array.
     */
    public byte[] serialize() {
        int totalLength = 4 + 1 + payload.length; // 4 bytes for length, 1 for type
        byte[] out = new byte[totalLength];

        // write length of the payload (1 byte type + payload)
        int payloadLength = 1 + payload.length;
        out[0] = (byte)((payloadLength >> 24) & 0xFF);
        out[1] = (byte)((payloadLength >> 16) & 0xFF);
        out[2] = (byte)((payloadLength >> 8) & 0xFF);
        out[3] = (byte)(payloadLength & 0xFF);

        // write type
        out[4] = (byte)type.ordinal();

        // write payload
        System.arraycopy(payload, 0, out, 5, payload.length);

        return out;
    }

    /**
     * Deserializes a length-prefixed byte array to a {@link GamePacket}.
     *
     * @param data the raw packet content as a byte array
     *
     * @return the deserialized game packet
     */
    public static <E extends Enum<E>> GamePacket<E> deserialize(byte[] data, Class<E> enumClass) {
        if (data.length < 5) {
            LOG.warn("Failed to deserialize packet: not enough data");
            return null;
        }

        // read payload length
        int payloadLength = ((data[0] & 0xFF) << 24) |
                            ((data[1] & 0xFF) << 16) |
                            ((data[2] & 0xFF) << 8) |
                            (data[3] & 0xFF);

        if (payloadLength != data.length - 4) {
            LOG.warn("Failed to deserialize packet: length mismatch");
            return null;
        }

        E[] constants = enumClass.getEnumConstants();
        int typeIndex = data[4];
        if (typeIndex < 0 || typeIndex >= constants.length) {
            LOG.warn("Failed to deserialize packet, TYPE {} does not exist", typeIndex);
            return null;
        }

        byte[] payload = new byte[payloadLength - 1];
        System.arraycopy(data, 5, payload, 0, payload.length);
        return new GamePacket<>(constants[typeIndex], payload);
    }
}
