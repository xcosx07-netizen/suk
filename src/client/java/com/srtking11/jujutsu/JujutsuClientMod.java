package com.srtking11.jujutsu.network;

import com.srtking11.jujutsu.JujutsuMod;
import com.srtking11.jujutsu.state.PlayerJujutsuState;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class JujutsuPackets {

    public record ToggleFormPayload() implements CustomPayload {
        public static final Id<ToggleFormPayload> ID =
                new Id<>(Identifier.of(JujutsuMod.MOD_ID, "toggle_form"));
        public static final PacketCodec<RegistryByteBuf, ToggleFormPayload> CODEC =
                PacketCodec.unit(new ToggleFormPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record DomainPayload() implements CustomPayload {
        public static final Id<DomainPayload> ID =
                new Id<>(Identifier.of(JujutsuMod.MOD_ID, "domain"));
        public static final PacketCodec<RegistryByteBuf, DomainPayload> CODEC =
                PacketCodec.unit(new DomainPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record SyncStatePayload(int fingers, boolean sukunaForm, boolean gojoDomainActive, long domainCooldownUntilMs)
            implements CustomPayload {
        public static final Id<SyncStatePayload> ID =
                new Id<>(Identifier.of(JujutsuMod.MOD_ID, "sync_state"));
        public static final PacketCodec<RegistryByteBuf, SyncStatePayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.VAR_INT, SyncStatePayload::fingers,
                        PacketCodecs.BOOLEAN, SyncStatePayload::sukunaForm,
                        PacketCodecs.BOOLEAN, SyncStatePayload::gojoDomainActive,
                        PacketCodecs.VAR_LONG, SyncStatePayload::domainCooldownUntilMs,
                        SyncStatePayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void registerPayloadTypes() {
        PayloadTypeRegistry.playC2S().register(ToggleFormPayload.ID, ToggleFormPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(DomainPayload.ID, DomainPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncStatePayload.ID, SyncStatePayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(ToggleFormPayload.ID, (payload, context) ->
                context.server().execute(() -> JujutsuMod.handleToggleForm(context.player())));

        ServerPlayNetworking.registerGlobalReceiver(DomainPayload.ID, (payload, context) ->
                context.server().execute(() -> JujutsuMod.handleDomain(context.player())));
    }

    public static void syncState(ServerPlayerEntity player, PlayerJujutsuState.Data state) {
        ServerPlayNetworking.send(player, new SyncStatePayload(
                state.fingers,
                state.sukunaForm,
                state.gojoDomainActive,
                state.domainCooldownUntilMs
        ));
    }
}
