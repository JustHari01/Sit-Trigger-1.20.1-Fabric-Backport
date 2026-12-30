package dev.justhari.sit;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public final class Sit implements ModInitializer {
    private final Map<UUID,Seat> seats=new HashMap<>();

    static final class Seat extends ArmorStandEntity {
        Seat(World world,ServerPlayerEntity p) {
            super(world,p.getX(),p.getY()-0.95,p.getZ());
            var data=new NbtCompound();
            data.putBoolean("Small",true);
            data.putBoolean("Invisible",true);
            data.putInt("DisabledSlots",0x3f3f3f);
            readCustomDataFromNbt(data);
            setNoGravity(true);
            setInvulnerable(true);
            setSilent(true);
            setYaw(p.getYaw());
            addCommandTag("hari_sit_seat");
        }
        @Override public boolean shouldSave(){return false;}
        @Override public boolean saveNbt(NbtCompound nbt){return false;}
        @Override public boolean canHit(){return false;}
    }

    private void clear(UUID id) {
        Seat old=seats.remove(id);
        if(old!=null) old.discard();
    }

    private void sit(ServerPlayerEntity p) {
        if(!p.isAlive() || p.isSpectator() || p.isSleeping() || p.hasVehicle()
            || !p.isOnGround() || p.isTouchingWater() || p.isInLava() || p.isFallFlying()) return;
        clear(p.getUuid());
        Seat seat=new Seat(p.getWorld(),p);
        if(p.getWorld().spawnEntity(seat) && p.startRiding(seat,true))
            seats.put(p.getUuid(),seat);
        else seat.discard();
    }

    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server->{
            var board=server.getScoreboard();
            if(!board.containsObjective("sit"))
                board.addObjective("sit",ScoreboardCriterion.TRIGGER,Text.literal("Sit"),ScoreboardCriterion.RenderType.INTEGER);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->clear(handler.player.getUuid()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server->{
            for(UUID id:List.copyOf(seats.keySet())) clear(id);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            seats.entrySet().removeIf(entry->{
                var seat=entry.getValue();
                var rider=server.getPlayerManager().getPlayer(entry.getKey());
                if(rider==null || !rider.isAlive() || rider.getVehicle()!=seat || seat.isRemoved()
                    || rider.getWorld()!=seat.getWorld()) {
                    seat.discard();
                    return true;
                }
                seat.setYaw(rider.getYaw());
                return false;
            });
            var board=server.getScoreboard();
            var obj=board.getNullableObjective("sit");
            if(obj==null || obj.getCriterion()!=ScoreboardCriterion.TRIGGER) return;
            for(var player:server.getPlayerManager().getPlayerList()) {
                var score=board.getPlayerScore(player.getEntityName(),obj);
                if(!score.isLocked()) continue;
                boolean requested=score.getScore()>0;
                score.setScore(0);
                score.setLocked(false);
                if(requested) sit(player);
            }
        });
    }
}
