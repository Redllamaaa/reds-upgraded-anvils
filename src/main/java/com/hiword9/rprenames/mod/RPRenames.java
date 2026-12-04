package com.hiword9.rprenames.mod;

import com.hiword9.rprenames.mod.impl.renames_manager.updatable.parser.cem.CEMParser;
import com.hiword9.rprenames.mod.impl.renames_manager.updatable.parser.CITParser;
import com.hiword9.rprenames.mod.impl.renames_manager.updatable.parser.item_model.ItemModelParser;
import com.hiword9.rprenames.mod.impl.renames_manager.updatable.parser.item_model.properties.BuiltinRenameProperties;
import com.hiword9.rprenames.mod.impl.renames_manager.updatable.UpdatableRenamesManager;
import com.hiword9.rprenames.mod.item_group.RPRenamesItemGroup;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.util.List;
import java.util.function.BiConsumer;

public class RPRenames {
    public static final String MOD_ID = "rprenames";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Identifier RENAMES_RELOADER_ID = Identifier.fromNamespaceAndPath(MOD_ID, "renames_reloader");

    public static final UpdatableRenamesManager updatableRenamesManager = new UpdatableRenamesManager();
    public static final ItemModelParser itemModelParser = new ItemModelParser(updatableRenamesManager);
    public static final CITParser citParser = new CITParser(updatableRenamesManager);
    public static final CEMParser cemParser = new CEMParser(updatableRenamesManager);


    public static File getModConfigFile() {
        return FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json").toFile();
    }

    public static void onInit() {

        BuiltinRenameProperties.bootstrap();

        updatableRenamesManager.parsers.addAll(List.of(itemModelParser, citParser, cemParser));

    }

    public static Identifier asId(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @SuppressWarnings("unchecked")
    public static <T extends SharedSuggestionProvider> void registerCommand(CommandDispatcher<T> dispatcher, CommandBuildContext registryAccess) {
        RPRenamesCommand.register((CommandDispatcher<SharedSuggestionProvider>) dispatcher, registryAccess);
    }

    public static void registerItemGroup(BiConsumer<Identifier, CreativeModeTab> registry) {
        RPRenamesItemGroup.register(registry);
    }
}
