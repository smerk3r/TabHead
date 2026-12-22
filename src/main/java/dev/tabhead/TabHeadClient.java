package dev.tabhead;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TabHeadClient implements ClientModInitializer {
    public static final String MOD_ID = "tabhead";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("TabHead initialized: player skin heads will be shown before TAB names.");
    }
}
