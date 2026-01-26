package org.skyisland.item.skin.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.skyisland.item.skin.SkyIslandItemSkin;

@SuppressWarnings("UnstableApiUsage")
@Getter
@Setter
public class ReloadCommand {

    private static final String COMMAND = "itemskinreload";

    private static final String PERMISSION = "skyisland.item.skin.reload";
    public static final ReloadCommand INSTANCE = new ReloadCommand();

    private SkyIslandItemSkin plugin;

    public LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal(COMMAND)
                .requires(ctx -> ctx.getSender().hasPermission(PERMISSION))
                .executes(this::reload)
                .build();
    }

    private int reload(CommandContext<CommandSourceStack> command) {
        plugin.reload();
        var message = "%s reloaded!".formatted(plugin.getName());
        if (!(command.getSource().getSender() instanceof ConsoleCommandSender)) {
            command.getSource().getSender().sendMessage(message);
        }
        Bukkit.getConsoleSender().sendMessage(message);
        return Command.SINGLE_SUCCESS;
    }

}
