package com.kushuclient.cosmetics;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class KushuCosmeticsClient implements ClientModInitializer {
    public static final String MOD_ID = "kushucosmetics";

    public static final Identifier CAPE_ELECTRIC = Identifier.of(MOD_ID, "textures/cape_electric.png");
    public static final Identifier CAPE_MIDNIGHT = Identifier.of(MOD_ID, "textures/cape_midnight.png");
    public static final Identifier BADGE_FOUNDING = Identifier.of(MOD_ID, "textures/badge_founding.png");

    public static Identifier getActiveCape() {
        String c = KushuConfig.get().cape;
        if ("electric".equalsIgnoreCase(c)) return CAPE_ELECTRIC;
        if ("midnight".equalsIgnoreCase(c)) return CAPE_MIDNIGHT;
        return null;
    }

    @Override
    public void onInitializeClient() {
        KushuConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var keshavNode = dispatcher.register(ClientCommandManager.literal("keshav")
                .then(ClientCommandManager.literal("cape")
                    .then(ClientCommandManager.argument("style", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            builder.suggest("electric");
                            builder.suggest("midnight");
                            builder.suggest("none");
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            String style = StringArgumentType.getString(ctx, "style").toLowerCase();
                            if (!style.equals("electric") && !style.equals("midnight") && !style.equals("none")) {
                                ctx.getSource().sendFeedback(Text.literal("§b[Keshav] §fUse: §e/keshav cape electric §7| §emidnight §7| §enone"));
                                return 0;
                            }
                            KushuConfig.get().cape = style;
                            KushuConfig.save();
                            ctx.getSource().sendFeedback(Text.literal("§b[Keshav] §fEquipped cape: §b" + style));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("status")
                    .executes(ctx -> {
                        KushuConfig cfg = KushuConfig.get();
                        ctx.getSource().sendFeedback(Text.literal(
                            "§b[Keshav Cosmetics] §fCape: §b" + cfg.cape + " §7| Badge: §b" + (cfg.badgeEnabled ? "Founding K" : "off")
                        ));
                        return 1;
                    }))
            );
            dispatcher.register(ClientCommandManager.literal("kushu").redirect(keshavNode));
        });
    }
}
