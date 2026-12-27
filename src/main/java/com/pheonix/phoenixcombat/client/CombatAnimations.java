package com.pheonix.phoenixcombat.client;

import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Lightweight standalone third-person pose animation layer for Forge 1.16.5.
 * It blends poses with eased envelopes and does not require Epic Fight.
 *
 * This is a procedural model-pose system, not a skeletal animation engine:
 * it animates the local player's rendered model on this client.
 */
@Mod.EventBusSubscriber(value = net.minecraftforge.api.distmarker.Dist.CLIENT,
        modid = "phoenixcombat", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CombatAnimations {
    private static final Map<Integer, AnimationState> ACTIVE = new HashMap<>();
    private static boolean guarding;
    private static int lightComboSequence;

    private CombatAnimations() {}

    public static void trigger(PlayerEntity player, int action) {
        if (player == null) return;

        if (action == 3) {
            guarding = !guarding;
            return;
        }

        int duration;
        if (action == 2) duration = 16;
        else if (action == 1) duration = 20;
        else duration = 15;

        AnimationState state = new AnimationState(action, duration);
        if (action == 0) {
            state.sequence = lightComboSequence++ % 4;
        }
        ACTIVE.put(player.getEntityId(), state);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Iterator<Map.Entry<Integer, AnimationState>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            AnimationState state = it.next().getValue();
            state.age++;
            if (state.age >= state.duration) it.remove();
        }
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Fix player entity type in animation event
        if (entity == null) return;

        PlayerModel<?> model = event.getRenderer().getEntityModel();
        boolean localPlayer = entity == net.minecraft.client.Minecraft.getInstance().player;

        if (localPlayer && guarding) {
            applyGuard(model);
        }

        AnimationState state = ACTIVE.get(entity.getEntityId());
        if (state == null) return;

        float t = Math.min(1.0F, state.age / (float) state.duration);
        // Smooth rise and fall: no abrupt pose snapping at the start/end.
        float envelope = (float) Math.sin(Math.PI * smoothstep(t));
        if (envelope < 0.001F) return;

        if (state.action == 0) {
            applyLightCombo(model, state.sequence, envelope);
        } else if (state.action == 1) {
            applyHeavyStrike(model, envelope);
        } else if (state.action == 2) {
            applyDodge(model, envelope);
        }
    }

    private static float smoothstep(float x) {
        return x * x * (3.0F - 2.0F * x);
    }

    private static void applyLightCombo(PlayerModel<?> m, int move, float e) {
        // Four distinct, compact martial-arts poses with torso counter-rotation.
        switch (move) {
            case 0: // right jab
                m.bipedRightArm.rotateAngleX += -1.75F * e;
                m.bipedRightArm.rotateAngleY += -0.10F * e;
                m.bipedLeftArm.rotateAngleX += -0.35F * e;
                m.bipedBody.rotateAngleY += 0.16F * e;
                m.bipedBody.rotateAngleX += 0.04F * e;
                break;
            case 1: // left cross
                m.bipedLeftArm.rotateAngleX += -1.85F * e;
                m.bipedLeftArm.rotateAngleY += 0.10F * e;
                m.bipedRightArm.rotateAngleX += -0.30F * e;
                m.bipedBody.rotateAngleY += -0.22F * e;
                m.bipedBody.rotateAngleX += 0.06F * e;
                break;
            case 2: // hook
                m.bipedRightArm.rotateAngleX += -1.15F * e;
                m.bipedRightArm.rotateAngleZ += -0.72F * e;
                m.bipedBody.rotateAngleY += 0.30F * e;
                m.bipedLeftArm.rotateAngleX += -0.55F * e;
                break;
            default: // rising strike
                m.bipedRightArm.rotateAngleX += -2.05F * e;
                m.bipedRightArm.rotateAngleZ += -0.12F * e;
                m.bipedBody.rotateAngleX += 0.16F * e;
                m.bipedBody.rotateAngleY += -0.12F * e;
                m.bipedLeftArm.rotateAngleX += -0.45F * e;
                break;
        }
    }

    private static void applyHeavyStrike(PlayerModel<?> m, float e) {
        m.bipedRightArm.rotateAngleX += -2.15F * e;
        m.bipedRightArm.rotateAngleZ += -0.18F * e;
        m.bipedLeftArm.rotateAngleX += -0.55F * e;
        m.bipedBody.rotateAngleY += 0.28F * e;
        m.bipedBody.rotateAngleX += 0.14F * e;
        m.bipedLeftLeg.rotateAngleX += -0.10F * e;
        m.bipedRightLeg.rotateAngleX += 0.12F * e;
    }

    private static void applyDodge(PlayerModel<?> m, float e) {
        m.bipedBody.rotateAngleZ += 0.34F * e;
        m.bipedBody.rotateAngleX += 0.12F * e;
        m.bipedRightArm.rotateAngleX += -0.80F * e;
        m.bipedLeftArm.rotateAngleX += -0.80F * e;
        m.bipedRightArm.rotateAngleZ += -0.16F * e;
        m.bipedLeftArm.rotateAngleZ += 0.16F * e;
        m.bipedRightLeg.rotateAngleX += 0.32F * e;
        m.bipedLeftLeg.rotateAngleX += -0.22F * e;
    }

    private static void applyGuard(PlayerModel<?> m) {
        m.bipedRightArm.rotateAngleX += -1.05F;
        m.bipedRightArm.rotateAngleY += -0.28F;
        m.bipedLeftArm.rotateAngleX += -1.05F;
        m.bipedLeftArm.rotateAngleY += 0.28F;
        m.bipedBody.rotateAngleX += 0.06F;
    }

    private static final class AnimationState {
        final int action;
        final int duration;
        int age;
        int sequence;

        AnimationState(int action, int duration) {
            this.action = action;
            this.duration = duration;
        }
    }
}
