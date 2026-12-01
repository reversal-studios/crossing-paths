package com.logandhillon.fptgame.networking;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;

/**
 * A packet writer writes length-prefixed byte arrays to an output stream.
 * <p>
 * Packets are serialized by the caller before being written to the output stream.
 * <p>
 * This class is {@link AutoCloseable}, and should be used with a try-with-resources statement.
 *
 * @author Logan Dhillon
 */
public class PacketWriter implements AutoCloseable {
    private final BufferedOutputStream out;

    /**
     * Creates the internal print writer from an output stream
     *
     * @param out the output stream to write to
     */
    public PacketWriter(OutputStream out) {
        this.out = new BufferedOutputStream(out);
    }

    /**
     * Serializes and writes a packet to the output stream, effectively "sending" it.
     *
     * @param packet the {@link GamePacket} to send.
     */
    public void send(GamePacket<?> packet) {
        try {
            out.write(packet.serialize());
            out.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Builds a new NULL packet using the specified type and sends it.
     *
     * @param type the packet type to send
     */
    public <T extends Enum<T>> void send(T type) {
        send(new GamePacket<>(type));
    }

    /**
     * Closes the internal {@link PrintWriter}.
     */
    @Override
    public void close() {
        try {
            out.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}