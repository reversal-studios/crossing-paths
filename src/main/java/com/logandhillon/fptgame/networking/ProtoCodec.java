package com.logandhillon.fptgame.networking;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.protobuf.Parser;
import com.logandhillon.logangamelib.io.PacketCodec;

/**
 * A packet codec that uses a protobuf.
 *
 * @author Logan Dhillon
 */
public class ProtoCodec<M extends Message> implements PacketCodec<M> {
    private final Parser<M> parser;

    public ProtoCodec(Parser<M> parser) {
        this.parser = parser;
    }

    @Override
    public byte[] encode(M content) {
        return content.toByteArray();
    }

    @Override
    public M decode(byte[] payload) {
        try {
            return parser.parseFrom(payload);
        } catch (InvalidProtocolBufferException e) {
            throw new IllegalArgumentException("Invalid protocol message", e);
        }
    }
}
