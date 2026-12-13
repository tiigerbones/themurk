package com.enchantedwisp.murk.item;

//? if <1.21 {
/*import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// Worn on the head. Not an ArmorItem, so taking hits doesn't wear it down the vanilla way
// (FlowerCharms handles its own wear). Drawn by CrownRenderer on the client.
public class CrownItem extends CharmItem implements Equipable {
    public CrownItem(Properties properties, String tooltipKey) {
        super(properties, tooltipKey);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }
}
*///?}
