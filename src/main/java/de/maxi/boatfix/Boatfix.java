package de.maxi.boatfix;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.DistExecutor;

@Mod(Boatfix.MOD_ID)
public class Boatfix {
    public static final String MOD_ID = "boatfix";

    private int useItemCooldown = 0;

    public Boatfix() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            MinecraftForge.EVENT_BUS.register(this);
        });
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!Config.ENABLE_BOAT_FIX.get()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null || mc.gameMode == null) return;

        LocalPlayer player = mc.player;

        if (!(player.getVehicle() instanceof Boat)) {
            useItemCooldown = 0;
            return;
        }

        if (useItemCooldown > 0) {
            useItemCooldown--;
            return;
        }

        // Wenn Use-Key gehalten wird und Spieler Essen hat aber nicht isst -> Essen starten
        if (mc.options.keyUse.isDown() && !player.isUsingItem()) {
            InteractionHand hand = getEatingHand(player);
            if (hand != null) {
                // gameMode.useItem() sendet das ServerboundUseItemPacket an den Server
                // UND startet das Essen client-seitig korrekt
                mc.gameMode.useItem(player, hand);
                useItemCooldown = 4;
            }
        }
    }

    private InteractionHand getEatingHand(LocalPlayer player) {
        if (player.getMainHandItem().isEdible()) {
            return InteractionHand.MAIN_HAND;
        } else if (player.getOffhandItem().isEdible()) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }
}
