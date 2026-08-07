package astrazoey.scorch.network;

import astrazoey.scorch.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CurseExposureS2CPayload(int curseExposure) implements CustomPacketPayload {

    public static final Identifier CURSE_EXPOSURE_PAYLOAD_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "curse_exposure");
    public static final CustomPacketPayload.Type<CurseExposureS2CPayload> ID = new CustomPacketPayload.Type<>(CURSE_EXPOSURE_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, CurseExposureS2CPayload> CODEC = StreamCodec.composite(ByteBufCodecs.INT, CurseExposureS2CPayload::curseExposure, CurseExposureS2CPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
