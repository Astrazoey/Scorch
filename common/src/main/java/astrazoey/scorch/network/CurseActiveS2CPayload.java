package astrazoey.scorch.network;

import astrazoey.scorch.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CurseActiveS2CPayload(int curseActive) implements CustomPacketPayload {

    public static final Identifier CURSE_ACTIVE_PAYLOAD_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "curse_active");
    public static final Type<CurseActiveS2CPayload> ID = new Type<>(CURSE_ACTIVE_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, CurseActiveS2CPayload> CODEC = StreamCodec.composite(ByteBufCodecs.INT, CurseActiveS2CPayload::curseActive, CurseActiveS2CPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
