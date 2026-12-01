package com.logandhillon.fptgame.resource;

import com.logandhillon.fptgame.networking.proto.LevelProto;
import com.logandhillon.logangamelib.gfx.AtlasTile;
import com.logandhillon.logangamelib.gfx.TextureAtlas;
import com.logandhillon.logangamelib.io.ProtoSerializable;

/**
 * A version of the logangamelib {@link AtlasTile} that can be serialized into a {@link LevelProto.AtlasTile} protobuf.
 *
 * @author Logan Dhillon
 * @see ProtoSerializable
 */
public class SerializableAtlasTile extends AtlasTile implements ProtoSerializable<LevelProto.AtlasTile> {
    /**
     * Creates a new atlas tile
     *
     * @param atlas pointer to original texture atlas
     * @param row   row of tile in texture atlas
     * @param col   col of tile in texture atlas
     */
    public SerializableAtlasTile(TextureAtlas atlas, int row, int col) {
        super(atlas, row, col);
    }

    @Override
    public LevelProto.AtlasTile serialize() {
        return LevelProto.AtlasTile.newBuilder()
                                   .setAtlasPath(atlas.getPath())
                                   .setRow(row)
                                   .setCol(col)
                                   .build();
    }

    /**
     * Loads a message into a texture atlas
     *
     * @param msg encoded atlas tile protobuf message
     *
     * @return atlas tile
     */
    public static SerializableAtlasTile load(LevelProto.AtlasTile msg) {
        return new SerializableAtlasTile(TextureAtlas.load(msg.getAtlasPath()), msg.getRow(), msg.getCol());
    }
}
