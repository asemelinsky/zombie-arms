package com.example.zombiearms.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// HumanoidModel is used by player bodies and by their armor,
// so the armor sleeves move together with the arms.
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    // TAIL: runs after the game has posed the model, so our pose wins.
    @Inject(
        method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
        at = @At("TAIL")
    )
    private void zombiearms$raiseArms(HumanoidRenderState state, CallbackInfo ci) {
        // Players only: skeletons, armor stands and other mobs stay as they are.
        if (!(state instanceof AvatarRenderState)) {
            return;
        }

        // A small sway so the arms do not look frozen.
        float sway = (float) Math.sin(state.ageInTicks * 0.067F) * 0.05F;
        float straightAhead = (float) (-Math.PI / 2.0); // angles are in radians

        rightArm.xRot = straightAhead + sway;
        rightArm.yRot = -0.1F;
        rightArm.zRot = 0.0F;

        leftArm.xRot = straightAhead - sway;
        leftArm.yRot = 0.1F;
        leftArm.zRot = 0.0F;
    }
}
