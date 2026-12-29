package com.muayfight;

import com.muayfight.client.FightAnimator;
import com.muayfight.client.HealthHud;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class Network {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MuayFight.ID, "main"), () -> "3", "3"::equals, "3"::equals);

    public record Attack() {}

    public record Play(int entityId, int anim, int length) {}

    public record Bars(int bars) {}

    public record Size(int entityId, float height) {}

    static void register() {
        registerSize();
        registerBars();
        CHANNEL.registerMessage(0, Attack.class,
                (msg, buf) -> {},
                buf -> new Attack(),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer player = ctx.get().getSender();
                        if (player != null) ServerCombat.request(player);
                    });
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Play.class,
                (msg, buf) -> {
                    buf.writeVarInt(msg.entityId());
                    buf.writeVarInt(msg.anim());
                    buf.writeVarInt(msg.length());
                },
                buf -> new Play(buf.readVarInt(), buf.readVarInt(), buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> FightAnimator.play(msg.entityId(), Anim.values()[msg.anim()], msg.length())));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private static void registerSize() {
        CHANNEL.registerMessage(2, Size.class,
                (msg, buf) -> {
                    buf.writeVarInt(msg.entityId());
                    buf.writeFloat(msg.height());
                },
                buf -> new Size(buf.readVarInt(), buf.readFloat()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> FightAnimator.setHeight(msg.entityId(), msg.height())));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendHeight(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new Size(player.getId(), Height.get(player)));
    }

    public static void sendHeightTo(ServerPlayer watcher, ServerPlayer target) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> watcher),
                new Size(target.getId(), Height.get(target)));
    }

    private static void registerBars() {
        CHANNEL.registerMessage(3, Bars.class,
                (msg, buf) -> buf.writeVarInt(msg.bars()),
                buf -> new Bars(buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> HealthHud.set(msg.bars())));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendBars(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Bars(Stats.bars(player)));
    }

    public static void sendAttack() {
        CHANNEL.sendToServer(new Attack());
    }

    public static void sendAnim(ServerPlayer player, Anim anim, int length) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new Play(player.getId(), anim.ordinal(), length));
    }
}
