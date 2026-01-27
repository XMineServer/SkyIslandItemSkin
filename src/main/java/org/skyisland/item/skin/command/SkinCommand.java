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
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.Nullable;
import org.skyisland.item.skin.ItemSkinComponent;
import org.skyisland.item.skin.SkinConfiguration;
import org.skyisland.item.skin.SkinPatternComponent;
import org.skyisland.item.skin.item.ItemKey;
import org.skyisland.item.skin.item.ItemSkin;

import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings("UnstableApiUsage")
@Getter
@Setter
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
    private static final SimpleCommandExceptionType INTERNAL_ERROR = new SimpleCommandExceptionType(
            MessageComponentSerializer.message().serialize(net.kyori.adventure.text.Component.text("Internal plugin error!"))
    );
    private static final String COMMAND = "itemskin";
    private static final String PERMISSION = "skyisland.item.skin";
    private static final String PERMISSION_SET = "skyisland.item.skin.set";
    private static final String PERMISSION_GIVE = "skyisland.item.skin.give";
    private static final String PERMISSION_CLEAR = "skyisland.item.skin.clear";

    public static final SkinCommand INSTANCE = new SkinCommand();

    private static final String SKIN_ARGUMENT = "skin";
    private static final String PLAYER_ARGUMENT = "player";

    @Nullable
    private SkinConfiguration skinConfiguration;
    @Nullable
    private ItemSkinComponent itemSkinComponent;
    @Nullable
    private SkinPatternComponent skinPatternComponent;

    public LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal(COMMAND)
                .requires(ctx -> ctx.getSender().hasPermission(PERMISSION))
                .then(skinSetSubCommand())
                .then(skinClearSubCommand())
                .then(skinGiveSubCommand())
                .build();
    }

    private CommandNode<CommandSourceStack> skinGiveSubCommand() {
        return Commands
                .literal("give")
                .requires(ctx -> ctx.getSender().hasPermission(PERMISSION_GIVE))
                .then(this.skinGivePlayerSelector())
                .build();
    }

    private CommandNode<CommandSourceStack> skinGivePlayerSelector() {
        return Commands.argument(PLAYER_ARGUMENT, ArgumentTypes.player())
                .then(skinGiveSkinSelector())
                .build();
    }

    private CommandNode<CommandSourceStack> skinGiveSkinSelector() {
        return Commands.argument(SKIN_ARGUMENT, StringArgumentType.word())
                .suggests(this::allSkinSuggestions)
                .executes(this::giveSkin)
                .build();
    }

    private CommandNode<CommandSourceStack> skinClearSubCommand() {
        return Commands
                .literal("clear")
                .requires(ctx -> ctx.getExecutor() != null)
                .requires(ctx -> ctx.getSender().hasPermission(PERMISSION_CLEAR))
                .executes(this::clearSkin)
                .build();
    }

    private CommandNode<CommandSourceStack> skinSetSubCommand() {
        return Commands
                .literal("set")
                .requires(ctx -> ctx.getExecutor() != null)
                .requires(ctx -> ctx.getSender().hasPermission(PERMISSION_SET))
                .then(this.skinSetSelector())
                .build();
    }

    private CommandNode<CommandSourceStack> skinSetSelector() {
        return Commands.argument(SKIN_ARGUMENT, StringArgumentType.word())
                .suggests(this::skinSuggestionByCurrentItem)
                .executes(this::applySkin)
                .build();
    }

    private CompletableFuture<Suggestions> skinSuggestionByCurrentItem(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
        String remaining = builder.getRemaining();
        if (skinConfiguration == null) {
            throw INTERNAL_ERROR.create();
        }
        if (!(context.getSource().getExecutor() instanceof HumanEntity humanEntity)) {
            return builder.buildFuture();
        }
        return CompletableFuture.supplyAsync(() -> {
            var equipment = humanEntity.getEquipment();
            var item = equipment.getItemInMainHand();
            if (item.isEmpty()) {
                return builder.build();
            }
            var itemKey = ItemKey.fromItem(item);
            skinConfiguration.itemSkins(itemKey).stream()
                    .map(ItemSkin::skinName)
                    .filter(customModel -> customModel.toLowerCase(Locale.ROOT).startsWith(remaining.toLowerCase(Locale.ROOT)))
                    .forEach(builder::suggest);
            return builder.build();
        });
    }

    private CompletableFuture<Suggestions> allSkinSuggestions(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
        String remaining = builder.getRemaining();
        if (skinConfiguration == null) {
            throw INTERNAL_ERROR.create();
        }
        return CompletableFuture.supplyAsync(() -> {
            skinConfiguration.itemSkinDescriptions().stream()
                    .map(s -> s.itemSkin().skinName())
                    .filter(customModel -> customModel.toLowerCase(Locale.ROOT).startsWith(remaining.toLowerCase(Locale.ROOT)))
                    .forEach(builder::suggest);
            return builder.build();
        });
    }

    private int giveSkin(CommandContext<CommandSourceStack> command) throws CommandSyntaxException {
        var skinName = command.getArgument(SKIN_ARGUMENT, String.class);
        var playerResolver = command.getArgument(PLAYER_ARGUMENT, PlayerSelectorArgumentResolver.class);
        var player = playerResolver.resolve(command.getSource()).getFirst();
        if (skinName == null) {
            throw ERROR_SKIN_NOT_FOUND.create();
        }
        if (skinPatternComponent == null || skinConfiguration == null) {
            throw INTERNAL_ERROR.create();
        }
        var skin = skinConfiguration.itemSkinDescriptions().stream()
                .filter(s -> s.itemSkin().skinName().equals(skinName))
                .findFirst()
                .orElseThrow(() -> new CommandSyntaxException(
                        ERROR_SKIN_NOT_FOUND,
                        MessageComponentSerializer.message().serialize(net.kyori.adventure.text.Component.text("Skin not found!"))
                ));
        var pattern = skinPatternComponent.createPattern(skin);

        var lostItems = player.getInventory().addItem(pattern);
        lostItems.values().forEach((itemToDrop) ->
                player.getLocation().getWorld().dropItem(player.getLocation(), itemToDrop)
        );
        return Command.SINGLE_SUCCESS;
    }

    private int clearSkin(CommandContext<CommandSourceStack> command) throws CommandSyntaxException {
        if (!(command.getSource().getExecutor() instanceof HumanEntity humanEntity)) {
            throw ERROR_REQUIRE_PLAYER.create();
        }
        var equipment = humanEntity.getEquipment();
        var item = equipment.getItemInMainHand();
        if (item.isEmpty()) {
            throw ERROR_MUST_HOLD_ITEM.create();
        }
        if (itemSkinComponent == null) {
            throw INTERNAL_ERROR.create();
        }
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

        var item = equipment.getItemInMainHand();
        if (item.isEmpty()) {
            throw ERROR_MUST_HOLD_ITEM.create();
        }
        var itemKey = ItemKey.fromItem(item);
        if (skinConfiguration == null) {
            throw INTERNAL_ERROR.create();
        }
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
        if (itemSkinComponent == null) {
            throw INTERNAL_ERROR.create();
        }
        equipment.setItemInMainHand(itemSkinComponent.setSkin(item, skinIdentifier));
        command.getSource().getSender().sendMessage("Success set skin %s".formatted(skinIdentifier.itemSkin()));
        return Command.SINGLE_SUCCESS;
    }

}
