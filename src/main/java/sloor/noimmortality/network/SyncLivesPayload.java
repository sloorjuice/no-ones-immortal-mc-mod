package sloor.noimmortality.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import sloor.noimmortality.NoOnesImmortal;

public record SyncLivesPayload(int lives) implements CustomPayload {
    public static final CustomPayload.Id<SyncLivesPayload> ID =
            new CustomPayload.Id<>(Identifier.of(NoOnesImmortal.MOD_ID, "sync_lives"));

    public static final PacketCodec<RegistryByteBuf, SyncLivesPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.INTEGER, SyncLivesPayload::lives,
                    SyncLivesPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}