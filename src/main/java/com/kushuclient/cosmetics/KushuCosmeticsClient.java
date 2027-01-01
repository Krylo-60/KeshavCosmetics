package com.kushuclient.cosmetics;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class KushuCosmeticsClient implements ClientModInitializer {
    public static final String MOD_ID = "kushucosmetics";

    public static final Identifier CAPE_ELECTRIC = Identifier.fromNamespaceAndPath(MOD_ID, "textures/cape_electric.png");
    public static final Identifier CAPE_MIDNIGHT = Identifier.fromNamespaceAndPath(MOD_ID, "textures/cape_midnight.png");
    public static final Identifier CAPE_OBSIDIAN = Identifier.fromNamespaceAndPath(MOD_ID, "textures/cape_obsidian.png");
    public static final Identifier BADGE_FOUNDING = Identifier.fromNamespaceAndPath(MOD_ID, "textures/badge_founding.png");

    public static Identifier getActiveCape() {
        String c = KushuConfig.get().cape;
        if ("electric".equalsIgnoreCase(c)) return CAPE_ELECTRIC;
        if ("midnight".equalsIgnoreCase(c)) return CAPE_MIDNIGHT;
        if ("obsidian".equalsIgnoreCase(c)) return CAPE_OBSIDIAN;
        return null;
    }

    @Override
    public void onInitializeClient() {
        KushuConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var keshavNode = dispatcher.register(ClientCommands.literal("keshav")
                .then(ClientCommands.literal("cape")
                    .then(ClientCommands.argument("style", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            builder.suggest("electric");
                            builder.suggest("midnight");
                            builder.suggest("obsidian");
                            builder.suggest("none");
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            String style = StringArgumentType.getString(ctx, "style").toLowerCase();
                            if (!style.equals("electric") && !style.equals("midnight") && !style.equals("obsidian") && !style.equals("none")) {
                                ctx.getSource().sendFeedback(Component.literal("§b[Keshav] §fUse: §e/keshav cape electric §7| §emidnight §7| §eobsidian §7| §enone"));
                                return 0;
                            }
                            KushuConfig.get().cape = style;
                            KushuConfig.save();
                            ctx.getSource().sendFeedback(Component.literal("§b[Keshav] §fEquipped cape: §b" + style));
                            return 1;
                        })))
                .then(ClientCommands.literal("status")
                    .executes(ctx -> {
                        KushuConfig cfg = KushuConfig.get();
                        ctx.getSource().sendFeedback(Component.literal(
                            "§b[Keshav Cosmetics] §fCape: §b" + cfg.cape + " §7| Badge: §b" + (cfg.badgeEnabled ? "Founding K" : "off")
                        ));
                        return 1;
                    }))
            );
            // Keep /kushu as a legacy alias
            dispatcher.register(ClientCommands.literal("kushu").redirect(keshavNode));
        });
    }
}
