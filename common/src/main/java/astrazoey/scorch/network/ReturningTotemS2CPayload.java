package astrazoey.scorch.network;

import astrazoey.scorch.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public record ReturningTotemS2CPayload(ItemStack stack) implements CustomPacketPayload {

    public static final Identifier RETURNING_TOTEM_PAYLOAD_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "returning_totem");
    public static final CustomPacketPayload.Type<ReturningTotemS2CPayload> ID = new CustomPacketPayload.Type<>(RETURNING_TOTEM_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ReturningTotemS2CPayload> CODEC = StreamCodec.composite(ItemStack.STREAM_CODEC, ReturningTotemS2CPayload::stack, ReturningTotemS2CPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
