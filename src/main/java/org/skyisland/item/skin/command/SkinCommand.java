package org.skyisland.item.skin.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.HumanEntity;
import org.skyisland.item.skin.ItemSkinComponent;
import org.skyisland.item.skin.SkinConfiguration;
import org.skyisland.item.skin.item.ItemKey;
import org.skyisland.item.skin.item.ItemSkin;

import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings("UnstableApiUsage")
@RequiredArgsConstructor
public class SkinCommand {

    private static final SimpleCommandExceptionType ERROR_SKIN_NOT_FOUND = new SimpleCommandExceptionType(
            MessageComponentSerializer.message().serialize(net.kyori.adventure.text.Component.text("Skin not found!"))
    );
    private static final SimpleCommandExceptionType ERROR_REQUIRE_PLAYER = new SimpleCommandExceptionType(
            MessageComponentSerializer.message().serialize(net.kyori.adventure.text.Component.text("Must by run as player!"))
    );
    private static final SimpleCommandExceptionType ERROR_MUST_HOLD_ITEM = new SimpleCommandExceptionType(
            MessageComponentSerializer.message().serialize(net.kyori.adventure.text.Component.text("You must hold item!"))
    );
    private static final String COMMAND = "skin";
    private static final String PERMISSION = "skyisland.item.skin";
    private static final String PERMISSION_SET = "skyisland.item.skin.set";
    private static final String PERMISSION_CLEAR = "skyisland.item.skin.clear";

    private static final String SKIN_ARGUMENT = "skin";

    private final SkinConfiguration skinConfiguration;
    private final ItemSkinComponent itemSkinComponent;

    public LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal(COMMAND)
                .requires(ctx -> ctx.getSender().hasPermission(PERMISSION))
                .requires(ctx -> ctx.getExecutor() != null)
                .then(skinSetSubCommand())
                .then(skinClearSubCommand())
                .build();
    }

    private CommandNode<CommandSourceStack> skinSetSubCommand() {
        return Commands
                .literal("set")
                .requires(ctx -> ctx.getSender().hasPermission(PERMISSION_SET))
                .then(this.skinSetSelector())
                .build();
    }

    private CommandNode<CommandSourceStack> skinClearSubCommand() {
        return Commands
                .literal("clear")
                .requires(ctx -> ctx.getSender().hasPermission(PERMISSION_CLEAR))
                .executes(this::clearSkin)
                .build();
    }

    private CommandNode<CommandSourceStack> skinSetSelector() {
        return Commands.argument(SKIN_ARGUMENT, StringArgumentType.word())
                .suggests(this::skinSuggestions)
                .executes(this::applySkin)
                .build();
    }

    private CompletableFuture<Suggestions> skinSuggestions(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        String remaining = builder.getRemaining();
        if (!(context.getSource().getExecutor() instanceof HumanEntity humanEntity)) {
            return builder.buildFuture();
        }
        return CompletableFuture.supplyAsync(() -> {
            var equipment = humanEntity.getEquipment();
            if (equipment == null) {
                return builder.build();
            }
            var item = equipment.getItemInMainHand();
            var itemKey = ItemKey.fromItem(item);
            skinConfiguration.itemSkins(itemKey).stream()
                    .map(ItemSkin::skinName)
                    .filter(customModel -> customModel.toLowerCase(Locale.ROOT).startsWith(remaining.toLowerCase(Locale.ROOT)))
                    .forEach(builder::suggest);
            return builder.build();
        });
    }

    private int clearSkin(CommandContext<CommandSourceStack> command) throws CommandSyntaxException {
        if (!(command.getSource().getExecutor() instanceof HumanEntity humanEntity)) {
            throw ERROR_REQUIRE_PLAYER.create();
        }
        var equipment = humanEntity.getEquipment();
        if (equipment == null) {
            throw ERROR_MUST_HOLD_ITEM.create();
        }
        var item = equipment.getItemInMainHand();
        itemSkinComponent.removeSkin(item).ifPresentOrElse(
                skinIdentifier -> command.getSource().getSender()
                        .sendMessage("Success clear skin %s".formatted(skinIdentifier.itemSkin())),
                () -> command.getSource().getSender()
                        .sendMessage("Item have no skin")
        );

        return Command.SINGLE_SUCCESS;
    }

    private int applySkin(CommandContext<CommandSourceStack> command) throws CommandSyntaxException {
        var skin = command.getArgument(SKIN_ARGUMENT, String.class);
        if (skin == null) {
            throw ERROR_SKIN_NOT_FOUND.create();
        }
        if (!(command.getSource().getExecutor() instanceof HumanEntity humanEntity)) {
            throw ERROR_REQUIRE_PLAYER.create();
        }
        var equipment = humanEntity.getEquipment();
        if (equipment == null) {
            throw ERROR_MUST_HOLD_ITEM.create();
        }
        var item = equipment.getItemInMainHand();
        var itemKey = ItemKey.fromItem(item);
        var optSkin = skinConfiguration.itemSkins(itemKey).stream()
                .filter(s -> s.itemKey().matchItem(item))
                .filter(s -> s.skinName().equals(skin))
                .map(skinConfiguration::getSkinDescription)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst();
        if (optSkin.isEmpty()) {
            throw ERROR_SKIN_NOT_FOUND.create();
        }
        var skinIdentifier = optSkin.get();
        equipment.setItemInMainHand(itemSkinComponent.setSkin(item, skinIdentifier));
        command.getSource().getSender().sendMessage("Success set skin %s".formatted(skinIdentifier.itemSkin()));
        return Command.SINGLE_SUCCESS;
    }

}
