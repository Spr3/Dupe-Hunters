package sapire.dupehunters.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.mixin.client.gametest.gui.ScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;


public class DupeHuntersClient implements ClientModInitializer {
	public static final String MOD_ID = "DupeHunters";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Screen storedScreen  = null;
	public static AbstractContainerMenu screendata = null;
	public static boolean SendUIPACKETS = true;
	public static boolean DelayUIPackets = true;
	public static ArrayList<Packet<?>> DelayedUIPackets = new ArrayList<>();

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (!(screen instanceof AbstractContainerScreen<?>)) return;
			Minecraft MinecraftClient = Minecraft.getInstance();
			Gui PlayerGui = MinecraftClient.gui;
			Screen MinecraftScreen = PlayerGui.screen();
			Player MinecraftPlayer = MinecraftClient.player;

			Button button1 = Button.builder(net.minecraft.network.chat.Component.literal("Close Without Packets"), button -> {
				PlayerGui.setScreen(null);
			}).bounds(6, 40, 130, 20).build();

			Button button2 = Button.builder(net.minecraft.network.chat.Component.literal("Save GUI"), button -> {
				storedScreen = MinecraftScreen;
				if (MinecraftPlayer != null) {
					screendata = MinecraftPlayer.containerMenu;
				}
			}).bounds(6, 60, 130, 20).build();

			Button button7 = Button.builder(Component.literal("Load Gui"), button -> {
				PlayerGui.toastManager().addToast(
						new SystemToast(SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.nullToEmpty(storedScreen.getTitle().getString()), Component.nullToEmpty("This is a toast."))
				);
				PlayerGui.setScreen(storedScreen);
				if (MinecraftPlayer != null) {
					MinecraftPlayer.containerMenu = screendata;
				}
			}).bounds(6, 160, 130, 20).build();

			Button button3 = Button.builder(Component.literal("Delay Packets: " + !DelayUIPackets), button -> {
				DelayUIPackets = !DelayUIPackets;
				button.setMessage(Component.literal("Delay Packets: "+ !DelayUIPackets));
				if(DelayUIPackets && MinecraftClient.getConnection() != null) {
					PlayerGui.toastManager().addToast(
							new SystemToast(SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.nullToEmpty(Integer.toString(DelayedUIPackets.toArray().length) + " packets were sent"), Component.nullToEmpty("This is a toast."))
					);
					for (Packet<?> packet : DelayedUIPackets) {
						MinecraftClient.getConnection().send(packet);
					}
					if (MinecraftPlayer != null) {
						PlayerGui.toastManager().addToast(
								new SystemToast(SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.nullToEmpty("YAY"), Component.nullToEmpty("This is a toast."))
						);
					}
					DelayedUIPackets.clear();
				}
			}).bounds(6, 80, 130, 20).build();

			Button button4 = Button.builder(Component.literal("Send Packets: "+ SendUIPACKETS), button -> {
				SendUIPACKETS = !SendUIPACKETS;
				button.setMessage(Component.literal("Send Packets: " + SendUIPACKETS));
			}).bounds(6, 100, 130, 20).build();

			Button button6 = Button.builder(Component.literal("Send Packets + Disconnect"), button -> {
				DelayUIPackets = !DelayUIPackets;
				if(DelayUIPackets && MinecraftClient.getConnection() != null) {
					PlayerGui.toastManager().addToast(
							new SystemToast(SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.nullToEmpty(Integer.toString(DelayedUIPackets.toArray().length) + " packets were sent"), Component.nullToEmpty("This is a toast."))
					);
					for (Packet<?> packet : DelayedUIPackets) {
						MinecraftClient.getConnection().send(packet);
					}
					DelayedUIPackets.clear();
				}
				MinecraftClient.gui.setScreen(null);
				if (MinecraftClient.level != null) {
					MinecraftClient.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
				}
			}).bounds(6, 140, 130, 20).build();

			Button button5 = Button.builder(Component.literal("De-Sync"), button -> {
				if (MinecraftPlayer != null && MinecraftClient.getConnection() != null) {
					MinecraftClient.getConnection().send(new ServerboundContainerClosePacket(MinecraftPlayer.containerMenu.containerId));
				}
			}).bounds(6, 120, 130, 20).build();


			Screens.getWidgets(screen).add(button1);
			Screens.getWidgets(screen).add(button2);
			Screens.getWidgets(screen).add(button3);
			Screens.getWidgets(screen).add(button4);
			Screens.getWidgets(screen).add(button5);
			Screens.getWidgets(screen).add(button6);
			Screens.getWidgets(screen).add(button7);
		});
	}
}