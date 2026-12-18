package com.triplepickaxe.enchantment;

import com.triplepickaxe.TriplePickaxe;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class TripleEnchantments {
    public static final RegistryKey<Enchantment> TRIPLE_PICKAXE =
            RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(TriplePickaxe.MOD_ID, "triple_pickaxe"));

    private TripleEnchantments() {}

    public static boolean has(World world, ItemStack stack) {
        if (stack.isEmpty()) return false;
        return world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(TRIPLE_PICKAXE)
                .map(e -> EnchantmentHelper.getLevel(e, stack) > 0).orElse(false);
    }
}
