package com.monsterhunter.enchants;

import com.monsterhunter.enchants.api.CustomEnchant;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Monster;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PageLootManager implements Listener {

    private final Main plugin;
    private final Random random = new Random();
    public static final String PAGE_KEY_ID = "mh_page_enchant_id"; // Chave pública pra gente usar no craft depois

    public PageLootManager(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMobKill(EntityDeathEvent event) {
        // Regra: Apenas Monstros (Zumbi, Esqueleto, Creeper...)
        if (!(event.getEntity() instanceof Monster)) return;

        // Chance de 5% (0.05)
        if (random.nextDouble() > 0.05) return;

        // 1. Escolhe um encantamento aleatório da lista registrada
        List<CustomEnchant> allEnchants = new ArrayList<>(plugin.getManager().getAllEnchants());
        if (allEnchants.isEmpty()) return;
        
        CustomEnchant chosen = allEnchants.get(random.nextInt(allEnchants.size()));

        // 2. Cria a Folha (Página)
        ItemStack page = createPage(chosen);

        // 3. Dropa no chão
        event.getDrops().add(page);
    }

    // Método auxiliar para criar a folha bonita
    public ItemStack createPage(CustomEnchant enchant) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();

        // Nome: "Página de Vampirismo" (na cor da raridade)
        meta.setDisplayName(enchant.getRarity().getColor() + "Página de " + enchant.getName());

        List<String> lore = new ArrayList<>();
        lore.add("§7Fragmento de conhecimento antigo.");
        lore.add(" ");
        lore.add("§eReceita do Grimório:");
        lore.add("§f3x Páginas iguais");
        lore.add("§f1x Couro");
        meta.setLore(lore);

        // MARCA A PÁGINA: "Eu pertenço ao encantamento X"
        NamespacedKey key = new NamespacedKey(plugin, PAGE_KEY_ID);
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, enchant.getId());

        item.setItemMeta(meta);
        return item;
    }
}