package com.ejemplo.chatpormundo;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class ChatPorMundo extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("ChatPorMundo activado: Solo separa el chat por mundo.");
    }

    private String obtenerGrupoMundo(World world) {
        String nombre = world.getName();
        FileConfiguration config = getConfig();

        if (config.contains("juntados." + nombre)) {
            return config.getString("juntados." + nombre);
        }

        return nombre.replace("_nether", "")
                     .replace("_the_end", "")
                     .replace("_end", "");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void alChatearPaper(AsyncChatEvent event) {
        String grupoEmisor = obtenerGrupoMundo(event.getPlayer().getWorld());
        event.viewers().removeIf(audience -> {
            if (audience instanceof Player receptor) {
                return !obtenerGrupoMundo(receptor.getWorld()).equals(grupoEmisor);
            }
            return false;
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void alChatearClasico(AsyncPlayerChatEvent event) {
        String grupoEmisor = obtenerGrupoMundo(event.getPlayer().getWorld());
        event.getRecipients().removeIf(receptor ->
                !obtenerGrupoMundo(receptor.getWorld()).equals(grupoEmisor)
        );
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("jtchat")) {
            if (!sender.hasPermission("chatpormundo.admin")) {
                sender.sendMessage(ChatColor.RED + "No tienes permiso para usar este comando.");
                return true;
            }
            if (args.length != 2) {
                sender.sendMessage(ChatColor.RED + "Uso: /jtchat <mundo_origen> <mundo_destino>");
                return true;
            }
            String origen = Arrays.asList(args).get(0);
            String destino = Arrays.asList(args).get(1);

            getConfig().set("juntados." + origen, destino);
            saveConfig();
            sender.sendMessage(ChatColor.GREEN + "¡Listo! El chat de " + ChatColor.YELLOW + origen + ChatColor.GREEN + " ahora se comparte con " + ChatColor.YELLOW + destino + ChatColor.GREEN + ".");
            return true;
        }
        return false;
    }
}
