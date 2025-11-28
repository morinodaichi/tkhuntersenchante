package com.monsterhunter.enchants.impl;

import com.monsterhunter.enchants.api.CustomEnchant;
import com.monsterhunter.enchants.api.Rarity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class AquaticLung extends CustomEnchant {

    public AquaticLung() {
        super("aquaticlung", "Aquatic Lung", Rarity.EPIC, 1);
    }

    @Override
    public void onArmorTick(Player player, int level) {
        // Water Breathing + Conduit Power (Visão e Mineração na água)
        player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 40, 0, false, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.CONDUIT_POWER, 40, 0, false, false, false));
    }
}