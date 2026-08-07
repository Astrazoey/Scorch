package astrazoey.scorch.network;

import astrazoey.scorch.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record StriderDataS2CPayload(UUID uuid, boolean hasHair, int hairStyle) implements CustomPacketPayload {
    public static final Type<StriderDataS2CPayload> ID = new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "strider_data"));

    private static final StreamCodec<RegistryFriendlyByteBuf, UUID> UUID_CODEC = StreamCodec.of(
            (buf, uuid) -> {
                buf.writeLong(uuid.getMostSignificantBits());
                buf.writeLong(uuid.getLeastSignificantBits());
            },
            buf -> new UUID(buf.readLong(), buf.readLong())
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, StriderDataS2CPayload> CODEC = StreamCodec.composite(
            UUID_CODEC, StriderDataS2CPayload::uuid,
            ByteBufCodecs.BOOL, StriderDataS2CPayload::hasHair,
            ByteBufCodecs.INT, StriderDataS2CPayload::hairStyle,
            StriderDataS2CPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
