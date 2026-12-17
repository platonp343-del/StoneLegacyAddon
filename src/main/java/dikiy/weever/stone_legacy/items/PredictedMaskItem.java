package dikiy.weever.stone_legacy.items;

import com.github.standobyte.jojo.block.StoneMaskBlock;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.init.power.non_stand.ModPowers;
import com.github.standobyte.jojo.item.StoneMaskItem;
import com.github.standobyte.jojo.power.impl.nonstand.INonStandPower;
import com.github.standobyte.jojo.power.impl.nonstand.type.pillarman.PillarmanData;
import dikiy.weever.stone_legacy.capability.PillarmanUtilProvider;
import dikiy.weever.stone_legacy.event.UltimateLifeformHandler;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;

import java.util.List;

public class PredictedMaskItem extends StoneMaskItem {
    private final PillarmanData.Mode predictionMode;

    public PredictedMaskItem(IArmorMaterial material, EquipmentSlotType slot, Properties properties, StoneMaskBlock block) {
        super(material, slot, properties, block);
        this.predictionMode = properties.predictionMode;
    }

    public PillarmanData.Mode getMode() {
        return this.predictionMode;
    }

    public PillarmanData.Mode getPredictionMode() {
        return this.predictionMode;
    }

    @Override
    public void onArmorTick(ItemStack stack, World world, PlayerEntity player) {
        if (!world.isClientSide() && player.hasEffect(ModStatusEffects.BLEEDING.get())) {
            if (tryActivateUltimate(player, stack)) {
                return;
            }
        }
        super.onArmorTick(stack, world, player);
    }

    private boolean tryActivateUltimate(PlayerEntity player, ItemStack stack) {
        boolean isPillarman = INonStandPower.getNonStandPowerOptional(player)
                .map(power -> power.getType() == ModPowers.PILLAR_MAN.get())
                .orElse(false);

        if (!isPillarman) {
            return false;
        }

        player.getCapability(PillarmanUtilProvider.CAPABILITY).ifPresent(cap -> {
            cap.setUltimateLifeform(true);
            cap.setHamonUser(true);
        });

        UltimateLifeformHandler.applyUltimateAttributes(player);
        player.setHealth(player.getMaxHealth());
        player.playSound(SoundEvents.TOTEM_USE, 1.0F, 1.0F);
        player.addEffect(new EffectInstance(ModStatusEffects.RESOLVE.get(), 600, 2));

        grantUltimateAdvancement(player);
        returnMaskToInventory(player, stack);
        return true;
    }

    private void grantUltimateAdvancement(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            if (serverPlayer.getServer() != null) {
                Advancement advancement = serverPlayer.getServer().getAdvancements()
                        .getAdvancement(new ResourceLocation("stone_legacy", "ultimate_lifeform"));
                if (advancement != null) {
                    AdvancementProgress progress = serverPlayer.getAdvancements().getOrStartProgress(advancement);
                    if (!progress.isDone()) {
                        for (String criterion : progress.getRemainingCriteria()) {
                            serverPlayer.getAdvancements().award(advancement, criterion);
                        }
                    }
                }
            }
        }
    }

    private void returnMaskToInventory(PlayerEntity player, ItemStack stack) {
        ItemStack maskCopy = stack.copy();
        maskCopy.setCount(1);

        Iterable<ItemStack> armor = player.getArmorSlots();
        if (armor instanceof List) {
            List<ItemStack> armorList = (List<ItemStack>) armor;
            int headIndex = EquipmentSlotType.HEAD.getIndex();
            if (armorList.get(headIndex) == stack) {
                armorList.set(headIndex, ItemStack.EMPTY);
            }
        }
        if (!player.inventory.add(maskCopy)) {
            player.drop(maskCopy, false);
        }
    }

    public static class Properties extends Item.Properties {
        private PillarmanData.Mode predictionMode;

        public Properties prediction(PillarmanData.Mode mode) {
            this.predictionMode = mode;
            return this;
        }
    }
}
