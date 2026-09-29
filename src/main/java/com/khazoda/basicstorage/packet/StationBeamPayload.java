package com.khazoda.basicstorage.packet;

import com.khazoda.basicstorage.Constants;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record StationBeamPayload(BlockPos origin, List<Target> targets) implements CustomPacketPayload {

  public record Target(BlockPos pos, int amount) {
    public static final StreamCodec<ByteBuf, Target> CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, Target::pos,
        ByteBufCodecs.VAR_INT, Target::amount,
        Target::new);
  }

  public static final CustomPacketPayload.Type<StationBeamPayload> ID = new CustomPacketPayload.Type<>(Constants.ID("station_beam"));

  public static final StreamCodec<ByteBuf, StationBeamPayload> CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC, StationBeamPayload::origin,
      Target.CODEC.apply(ByteBufCodecs.list()), StationBeamPayload::targets,
      StationBeamPayload::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return ID;
  }
}
