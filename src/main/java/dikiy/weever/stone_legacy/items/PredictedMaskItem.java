Iterable<ItemStack> armor = entity.getArmorSlots();
                    if (armor instanceof List) {
                        List<ItemStack> armorList = ((List<ItemStack>) armor);
                        int index = EquipmentSlotType.HEAD.getIndex();
                        if (armorList.get(index) == stack) {
                            armorList.set(index, ItemStack.EMPTY);
                        } else if (entity instanceof PlayerEntity) {
                            ((PlayerEntity) entity).inventory.setItem(itemSlot, ItemStack.EMPTY);
                        }
                    }
                } else {
                    // Обычное поведение для не-Пиларменов
                    ItemStack mask = new ItemStack(ModItems.STONE_MASK.get());
                    mask.setTag(stack.getTag());

                    Iterable<ItemStack> armor = entity.getArmorSlots();
                    if (armor instanceof List) {
                        List<ItemStack> armorList = ((List<ItemStack>) armor);
                        int index = EquipmentSlotType.HEAD.getIndex();
                        if (armorList.get(index) == stack) {
                            armorList.set(index, ItemStack.EMPTY);
                            entity.spawnAtLocation(mask);
                        } else if (entity instanceof PlayerEntity) {
                            ((PlayerEntity) entity).inventory.setItem(itemSlot, mask);
                        }
                    }
                }
            }
        }
    }

    public PillarmanData.Mode getMode() {
        return PREDICTED_MODE;
    }

    public static class Properties extends Item.Properties {
        private PillarmanData.Mode mode = PillarmanData.Mode.NONE;

        public Properties prediction(PillarmanData.Mode mode) {
            this.mode = mode;
            return this;
        }
    }
}
