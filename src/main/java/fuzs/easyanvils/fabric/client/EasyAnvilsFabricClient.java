package fuzs.easyanvils.fabric.client;

import com.hiword9.rprenames.loader.fabric.RPRenamesFabric;
import fuzs.easyanvils.common.EasyAnvils;
import fuzs.easyanvils.common.client.EasyAnvilsClient;
import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import net.fabricmc.api.ClientModInitializer;

public class EasyAnvilsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientModConstructor.construct(EasyAnvils.MOD_ID, EasyAnvilsClient::new);
        new RPRenamesFabric().onInitializeClient();
    }
}
