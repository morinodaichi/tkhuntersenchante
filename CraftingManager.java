package com.monsterhunter.enchants;

import com.monsterhunter.enchants.api.CustomEnchant;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class CraftingManager implements Listener {

    private final Main plugin;
    private final NamespacedKey BOOK_KEY;

    public CraftingManager(Main plugin) {
        this.plugin = plugin;
        this.BOOK_KEY = new NamespacedKey(plugin, "mh_enchant_book_id");
    }
    
    // NOTA: Removi o loadRecipes() porque agora o craft é dinâmico no BookCraftManager

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        ItemStack[] matrix = event.getInventory().getMatrix();
        
        ItemStack equipment = null;
        ItemStack customBook = null;

        // Procura: 1 Equipamento + 1 Livro Nosso
        for (ItemStack item : matrix) {
            if (item == null || item.getType() == Material.AIR) continue;

            if (isCustomBook(item)) {
                if (customBook != null) return; 
                customBook = item;
            } else if (isEquipment(item.getType())) {
                if (equipment != null) return;
                equipment = item;
            } else {
                return; // Lixo na bancada
            }
        }

        if (equipment != null && customBook != null) {
            // Lógica de Fusão
            String enchantId = customBook.getItemMeta().getPersistentDataContainer().get(BOOK_KEY, PersistentDataType.STRING);
            int level = customBook.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "mh_book_level"), PersistentDataType.INTEGER);
            CustomEnchant enchant = plugin.getManager().getEnchant(enchantId);

            if (enchant == null) return;

            ItemStack result = equipment.clone();
            ItemMeta meta = result.getItemMeta();
            NamespacedKey key = new NamespacedKey(plugin, "mh_" + enchantId);

            // Verifica se já tem o nível
            int currentLevel = meta.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
            if (currentLevel >= level) return; 

            // Aplica
            meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, level);
            List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
            lore.removeIf(l -> l.contains(enchant.getDisplayName()));
            lore.add(enchant.getDisplayName() + " " + toRoman(level));
            meta.setLore(lore);
            
            result.setItemMeta(meta);
            event.getInventory().setResult(result);
        }
    }

    private boolean isCustomBook(ItemStack item) {
        if (item.getType() != Material.ENCHANTED_BOOK) return false;
        if (item.getItemMeta() == null) return false;
        return item.getItemMeta().getPersistentDataContainer().has(BOOK_KEY, PersistentDataType.STRING);
    }

    private boolean isEquipment(Material mat) {
        String name = mat.name();
        // Adicionei ELYTRA e SHIELD na lista pra ficar completo
        return name.endsWith("_SWORD") || name.endsWith("_AXE") || 
               name.endsWith("_PICKAXE") || name.endsWith("_SPADE") || name.endsWith("_HOE") ||
               name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") || 
               name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS") || 
               name.equals("BOW") || name.equals("CROSSBOW") || name.equals("TRIDENT") || 
               name.equals("ELYTRA") || name.equals("SHIELD");
    }

    private String toRoman(int n) {
        return switch (n) { case 1->"I"; case 2->"II"; case 3->"III"; case 4->"IV"; case 5->"V"; default->String.valueOf(n); };
    }
}