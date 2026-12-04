package com.hiword9.rprenames.mod.impl.renames_manager.updatable;

import com.hiword9.rprenames.mod.RPRenames;
import com.hiword9.rprenames.mod.item_group.RPRenamesItemGroup;
import com.hiword9.rprenames.api.core.rename.Rename;
import com.hiword9.rprenames.api.ext.renames_manager.parser.Parser;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static com.hiword9.rprenames.util.Util.*;

public class UpdatableRenamesManager implements PreparableReloadListener {
    private final Map<Item, List<Rename>> renames = new HashMap<>();
    public final List<Parser> parsers = new ArrayList<>();

    public synchronized List<Rename> getAllRenames() {
        return renames.values().stream().flatMap(Collection::stream).distinct().toList();
    }

    public synchronized List<Rename> getRenames(Item item) {
        var l = renames.get(item);
        return l == null ? List.of() : List.copyOf(l);
    }

    public boolean addRename(Rename rename) {
        return addRename(rename.getItem(), rename);
    }

    public synchronized boolean addRename(Item item, Rename rename) {
        return renames.computeIfAbsent(item, i -> new ArrayList<>()).add(rename);
    }

    public synchronized boolean removeRename(Item item, Rename rename) {
        var l = renames.get(item);
        return l != null && l.remove(rename);
    }

    public synchronized void clearRenames() {
        renames.clear();
    }

    public void updateRenames() {
        updateRenames(client().getResourceManager(), Profiler.get());
    }

    public synchronized void updateRenames(ResourceManager resourceManager, ProfilerFiller profiler) {
        profiler.push(RPRenames.MOD_ID + ":reloading_renames");

        RPRenames.LOGGER.info("Started collecting resource pack renames");
        long startTime = System.currentTimeMillis();

        clearRenames();
        for (Parser parser : parsers) parser.parse(resourceManager, profiler);

        RPRenamesItemGroup.update();

        RPRenames.LOGGER.info(
                "Finished collecting resource pack renames [{}s] ({} in total)",
                String.format(Locale.ROOT, "%.3f", (System.currentTimeMillis() - startTime) / 1000.0),
                getAllRenames().size()
        );

        profiler.pop();
    }

    @Override
    public CompletableFuture<Void> reload(
            PreparableReloadListener.SharedState store,
            Executor prepareExecutor,
            PreparableReloadListener.PreparationBarrier reloadSynchronizer,
            Executor applyExecutor
    ) {
        return CompletableFuture.supplyAsync(() -> {
            if (config().updateConfig) updateRenames(store.resourceManager(), Profiler.get());
            return null;
        }, prepareExecutor).thenCompose(reloadSynchronizer::wait).thenAcceptAsync(o -> {}, applyExecutor);
    }
}
