package com.techmonkey.tosstofeed;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TossToFeed implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("toss_to_feed");

    @Override
    public void onInitialize() {
        LOGGER.info("Toss to Feed: animals will eat food dropped near them");
    }
}
