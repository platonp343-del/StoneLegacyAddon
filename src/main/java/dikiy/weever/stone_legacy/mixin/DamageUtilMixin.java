package dikiy.weever.stone_legacy.mixin;

import com.github.standobyte.jojo.util.mc.damage.DamageUtil;
import dikiy.weever.stone_legacy.event.UltimateLifeformHandler;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DamageUtil.class, remap = false)
public class DamageUtilMixin {

    @Inject(method = "dealUltravioletDamage", at = @At("HEAD"), cancellable = true)
    private static void onDealUltravioletDamage(LivingEntity target, float amount, net.minecraft.entity.Entity dmgSource, net.minecraft.util.math.vector.Vector3d knockbackVec, boolean renderParticles, CallbackInfoReturnable<Boolean> cir) {
        if (target != null && UltimateLifeformHandler.isUltimatePillarman(target)) {
            cir.setReturnValue(false);
        }
    }
}
