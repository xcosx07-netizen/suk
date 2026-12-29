package com.srtking11.jujutsu.item;

import com.srtking11.jujutsu.network.JujutsuPackets;
import com.srtking11.jujutsu.state.PlayerJujutsuState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class SukunaFingerItem extends Item {
    public SukunaFingerItem(Settings settings) {
        super(settings);
    }

    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);

        if (!world.isClient() && user instanceof ServerPlayerEntity player) {
            var state = PlayerJujutsuState.get(player.getUuid());
            if (state.fingers < 20) {
                state.fingers++;
                player.sendMessage(Text.literal("Sukuna Fingers: " + state.fingers + "/20"), true);
            } else {
                player.sendMessage(Text.literal("Max Sukuna Fingers reached (20/20)"), true);
            }
            JujutsuPackets.syncState(player, state);
        }

        return result;
    }
}
