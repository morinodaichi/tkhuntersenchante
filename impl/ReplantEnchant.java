package com.monsterhunter.enchants.impl;

import com.monsterhunter.enchants.api.CustomEnchant;
import com.monsterhunter.enchants.api.Rarity;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

public class ReplantEnchant extends CustomEnchant {

    public ReplantEnchant() {
        super("replant", "Auto Replant", Rarity.UNCOMMON, 1);
    }

    @Override
    public void onBlockBreak(Player player, int level, BlockBreakEvent event) {
        Block block = event.getBlock();
        Material type = block.getType();

        // Verifica se é colheita (Trigo, Cenoura, Batata)
        if (block.getBlockData() instanceof Ageable) {
            Ageable ageable = (Ageable) block.getBlockData();
            
            // Só funciona se estiver maduro (idade máxima)
            if (ageable.getAge() == ageable.getMaximumAge()) {
                // Deixa dropar normalmente, mas...
                // Reagendamos o plantio para 2 ticks depois (para não bugar o drop)
                com.monsterhunter.enchants.Main.getInstance().getServer().getScheduler().runTaskLater(
                    com.monsterhunter.enchants.Main.getInstance(), 
                    () -> block.setType(type), 
                    2L
                );
            }
        }
    }
}