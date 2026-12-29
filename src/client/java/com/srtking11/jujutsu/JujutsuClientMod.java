package com.srtking11.jujutsu;

import com.srtking11.jujutsu.network.JujutsuPackets;
import com.srtking11.jujutsu.state.PlayerJujutsuState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class JujutsuClientMod implements ClientModInitializer {
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(JujutsuMod.MOD_ID, "jujutsu"));

    private static KeyBinding toggleFormKey;
    private static KeyBinding domainKey;

    @Override
    public void onInitializeClient() {
        toggleFormKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.jujutsu.toggle_form",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                CATEGORY
        ));

        domainKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.jujutsu.domain",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        ));

        ClientPlayNetworking.registerGlobalReceiver(JujutsuPackets.SyncStatePayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    MinecraftClient client = context.client();
                    if (client.player == null) {
                        return;
                    }
                    PlayerJujutsuState state = PlayerJujutsuState.get(client.player.getUuid());
                    state.fingers = payload.fingers();
                    state.sukunaForm = payload.sukunaForm();
                    state.gojoDomainActive = payload.gojoDomainActive();
                    state.domainCooldownUntilMs = payload.domainCooldownUntilMs();
                }));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }
            while (toggleFormKey.wasPressed()) {
                ClientPlayNetworking.send(new JujutsuPackets.ToggleFormPayload());
            }
            while (domainKey.wasPressed()) {
                ClientPlayNetworking.send(new JujutsuPackets.DomainPayload());
            }
        });
    }
}
