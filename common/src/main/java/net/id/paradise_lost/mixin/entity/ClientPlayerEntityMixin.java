package net.id.paradise_lost.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.id.paradise_lost.block.blockentity.ParadiseHangingSignBlockEntity;
import net.id.paradise_lost.item.armor.FloatyLeggingsItem;
import net.id.paradise_lost.util.GameRuleHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class ClientPlayerEntityMixin {

    @Shadow
    @Final
    protected Minecraft minecraft;

    @Shadow
    public Input input;

    @Unique
    private int paradiseLost$floatyJumpToggleTimer = 0;

    @Unique
    private boolean paradiseLost$floatyWasJumping = false;

    @Inject(method = "openTextEdit", at = @At("HEAD"), cancellable = true)
    public void openEditSignScreen(SignBlockEntity sign, boolean front, CallbackInfo ci) {
        if (sign instanceof ParadiseHangingSignBlockEntity hangingSignBlockEntity) {
            minecraft.setScreen(new HangingSignEditScreen(hangingSignBlockEntity, front, minecraft.isTextFilteringEnabled()));
            ci.cancel();
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void paradiseLost$floatyDoubleJumpToggle(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (paradiseLost$floatyJumpToggleTimer > 0) {
            paradiseLost$floatyJumpToggleTimer--;
        }

        boolean jumping = input != null && input.jumping;
        boolean wearing = FloatyLeggingsItem.isWearing(player);
        boolean canToggleAnchor = FloatyLeggingsItem.isSurvivalLike(player);

        if (wearing && canToggleAnchor && !paradiseLost$floatyWasJumping && jumping) {
            if (paradiseLost$floatyJumpToggleTimer == 0) {
                paradiseLost$floatyJumpToggleTimer = FloatyLeggingsItem.JUMP_TOGGLE_TICKS;
            } else if (FloatyLeggingsItem.canAnchor(player)) {
                FloatyLeggingsItem.toggleAnchorFromClient(player);
                paradiseLost$floatyJumpToggleTimer = 0;
            }
        }

        paradiseLost$floatyWasJumping = jumping;
    }

    @WrapOperation(
        method = "aiStep",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;onGround()Z", ordinal = 0)
    )
    private boolean paradiseLost$anchoredCanStartRunning(LocalPlayer player, Operation<Boolean> onGround) {
        return onGround.call(player) || GameRuleHelper.clientAnchoredRun() && FloatyLeggingsItem.isAnchored(player);
    }
}
