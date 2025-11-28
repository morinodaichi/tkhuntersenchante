package com.monsterhunter.enchants.impl;

import com.monsterhunter.enchants.api.CustomEnchant;
import com.monsterhunter.enchants.api.Rarity;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

public class TunnelBoreEnchant extends CustomEnchant {

    public TunnelBoreEnchant() {
        super("tunnelbore", "Tunnel Bore", Rarity.EPIC, 1);
    }

    @Override
    public void onBlockBreak(Player player, int level, BlockBreakEvent event) {
        if (player.isSneaking()) return;

        Block current = event.getBlock();
        // Pega a direção que o player está a olhar para cavar "para frente"
        BlockFace face = player.getFacing(); 
        
        // Se estiver olhando muito para baixo ou para cima, muda a lógica? 
        // Simplificação: Cava na direção oposta à face do bloco (o "trás" do bloco)
        // Na verdade, queremos cavar na direção da visão do player.
        
        // Cava mais 2 blocos para frente
        for (int i = 1; i <= 2; i++) {
             Block target = current.getRelative(face.getOppositeFace(), i); // Opposite porque getFacing retorna a face "para voce" as vezes, depende da logica.
             // Correção: Player#getFacing retorna a direção CARDINAL (North, South...)
             
             Block next = current.getRelative(face, i); // Isso vai para frente
             if (next.getType().getHardness() > 0 && next.getType().getHardness() < 50) { // Não quebra bedrock
                 next.breakNaturally(player.getInventory().getItemInMainHand());
             }
        }
    }
}