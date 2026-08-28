package com.casketsounds;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.InventoryID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import okhttp3.OkHttpClient;
import org.slf4j.Logger;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@PluginDescriptor(
	name = "Casket Sounds"
)
public class CasketSoundsPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private CasketSoundsConfig config;

	@Inject
	private SoundEngine soundEngine;

	@Inject
	private ScheduledExecutorService executor;

	@Inject
	private OkHttpClient okHttpClient;

	@Override
	protected void startUp() throws Exception
	{
		executor.submit(() -> {
			FileManager.ensureDownloadDirectoryExists();
			FileManager.downloadAllMissingSounds(okHttpClient);
		});

		log.info("CasketSounds started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.info("CasketSounds stopped!");
	}

	@Subscribe
	public void onChatMessage(ChatMessage chatMessage) {
		if (chatMessage.getType() == ChatMessageType.MESBOX && chatMessage.getMessage().toLowerCase().contains("casket")) {
			int whichSound = ThreadLocalRandom.current().nextInt(1, 4);

			final Sound sound;
			switch(whichSound)
			{
				case(2):
					log.info("Playing CASKET2 sound.");
					sound = Sound.CASKET2;
					break;
				case(3):
					log.info("Playing CASKET3 sound.");
					sound = Sound.CASKET3;
					break;
				default:
					log.info("Playing default CASKET sound.");
					sound = Sound.CASKET;
			}

			// Opening the audio line blocks, so it must not happen on the client thread that called us
			executor.execute(() -> soundEngine.playClip(sound));
		}
	}

	@Provides
	CasketSoundsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CasketSoundsConfig.class);
	}
}
