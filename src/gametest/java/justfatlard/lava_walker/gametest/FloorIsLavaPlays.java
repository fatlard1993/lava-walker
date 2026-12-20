package justfatlard.lava_walker.gametest;

import java.util.List;
import java.util.Set;

import justfatlard.lava_walker.LavaWalker;
import justfatlard.pandorical.gametest.Pictures;
import justfatlard.pandorical.gametest.Smoke;
import justfatlard.pvp_dimensions.arena.Arena;
import justfatlard.pvp_dimensions.arena.Arenas;
import justfatlard.pvp_dimensions.preset.Preset;
import justfatlard.pvp_dimensions.world.Footprint;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/**
 * The floor is lava, played: an arena from a preset saved while the rule was this mod's, read now
 * as PvP Dimensions' rule with Lava Walker boots in its kit, everyone set down in them, the lava coming up through the ground layer by layer, and a player walking out over it on
 * the cobblestone the boots lay. With {@code -Ppictures} it photographs the round for the docs.
 */
public final class FloorIsLavaPlays implements FabricClientGameTest {
	private static final String RULE = "pvp-dimensions-justfatlard:floor_is_lava";
	private static final String LAYER = "pvp-dimensions-justfatlard:lava_layer";
	private static final String WAITED = "pvp-dimensions-justfatlard:lava_waited";
	/** As long as the setting allows between rises, so none comes while the test walks; the test hurries the ones it wants. */
	private static final int EVERY = 120;
	/** How far over the lava the walk goes: far enough for a path behind the walker. */
	private static final int OUT = 8;

	private static Start start;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();

			server.runOnServer(s -> {
				// A preset as it was saved while the rule was this mod's: read now, it names PvP Dimensions'
				// rule, and its boots are on the feet of the starter kit, in place of the leather pair.
				Preset preset = justfatlard.pvp_dimensions.preset.Presets.read(com.google.gson.JsonParser.parseString(
					"{\"name\":\"The floor is lava\",\"rules\":[\"lava-walker:floor_is_lava\"],\"settings\":{\"lava-walker:rise_every\":\""
						+ EVERY + "\",\"lava-walker:boots\":\"true\"}}").getAsJsonObject());
				check(preset.rules.equals(List.of(RULE)), "an old lava preset reads as " + preset.rules);
				check(String.valueOf(EVERY).equals(preset.settings.get("pvp-dimensions-justfatlard:rise_every")), "an old lava preset's settings read as " + preset.settings);
				preset.waitingRoom = false;
				preset.pvp = false;
				Arenas.Pending pending = Arenas.start(s, connection.getServerPlayer(), "floor-is-lava-test", preset,
					new Arenas.Start(Arenas.Invite.NOBODY, List.of(), false, true), complaint -> {
						throw new AssertionError("the arena would not start: " + complaint);
					});
				check(pending != null, "no arena");
			});
			server.waitFor(s -> arena(s) != null && arena(s).phase == Arena.Phase.LIVE
				&& connection.getServerPlayer().level().dimension().equals(arena(s).dimension) && arena(s).gameData.contains(LAYER), 2400);

			// Set down in Lava Walker boots, the lava waiting under the ground.
			int ground = server.computeOnServer(s -> {
				Arena arena = arena(s);
				ServerPlayer player = connection.getServerPlayer();
				ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
				var enchantment = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(LavaWalker.LAVA_WALKER);
				check(boots.is(Items.IRON_BOOTS) && EnchantmentHelper.getItemEnchantmentLevel(enchantment, boots) == 1,
					"the player was not set down in Lava Walker boots: " + boots);
				check(arena.gameData.getIntOr(LAYER, 0) < arena.surfaceY, "the lava began at or above the ground: " + arena.gameData);
				return arena.surfaceY;
			});

			// Kept from burning while the test hurries the lava up round wherever it was set down.
			server.runOnServer(s -> connection.getServerPlayer().addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 60)));

			// Rise by rise up to the ground, each one hurried to its last second and then left to the rule.
			for (int rises = 0; rises < 12 && layer(server) < ground; rises++) {
				int before = layer(server);
				server.runOnServer(s -> arena(s).gameData.putInt(WAITED, EVERY - 1));
				server.waitFor(s -> arena(s).gameData.getIntOr(LAYER, 0) == before + 1, 100);
			}
			check(layer(server) == ground, "the lava did not reach the ground");

			server.runOnServer(s -> {
				Arena arena = arena(s);
				ServerLevel level = (ServerLevel) connection.getServerPlayer().level();
				Footprint area = arena.footprint();
				int lava = 0;
				for (int x = area.minX(); x < area.maxX(); x++) {
					for (int z = area.minZ(); z < area.maxZ(); z++) {
						if (level.getFluidState(new BlockPos(x, ground, z)).is(Fluids.LAVA)) lava++;
						check(!level.getBlockState(new BlockPos(x, ground + 1, z)).is(Blocks.LAVA), "lava came up a layer early at " + x + ", " + z);
					}
				}
				check(lava > 0, "no lava on the ground after the rises");
				start = shore(level, area, ground);
				check(start != null, "nowhere on the shore looks out over open lava");
				// Moved by the server: a /tp inside an arena is taken for leaving, and asked about first.
				ServerPlayer player = connection.getServerPlayer();
				player.removeEffect(MobEffects.FIRE_RESISTANCE);
				player.clearFire();
				player.setHealth(player.getMaxHealth());
				player.teleportTo(level, start.at.getX() + 0.5, ground + 1, start.at.getZ() + 0.5, Set.of(), start.facing.toYRot(), 20F, true);
			});

			// Walk out over it.
			context.setScreen(() -> null);
			context.waitTicks(20);
			context.getInput().holdKey(options -> options.keyUp);
			context.waitTicks(OUT * 5);
			context.getInput().releaseKey(options -> options.keyUp);
			context.waitTicks(10);

			server.runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				ServerLevel level = (ServerLevel) player.level();
				int paved = 0;
				for (int step = 1; step <= OUT; step++) {
					if (level.getBlockState(start.at.relative(start.facing, step).atY(ground)).is(Blocks.COBBLESTONE)) paved++;
				}
				check(paved >= 4, "the walk out over the lava paved " + paved + " blocks");
				check(!player.isInLava() && !player.isOnFire() && player.getY() >= ground + 1, "the walker is in the lava at " + player.position());
				check(player.getHealth() == player.getMaxHealth(), "the walk out over the lava hurt: " + player.getHealth());
			});

			if (Pictures.wanted()) {
				// The docs' picture: the walker from the front, the path laid behind them across the lava.
				// Looking a little up, so the camera in front looks down on them and the lava, not up at the sky.
				server.runOnServer(s -> {
					ServerPlayer player = connection.getServerPlayer();
					player.teleportTo((ServerLevel) player.level(), player.getX(), player.getY(), player.getZ(), Set.of(), player.getYRot(), -25F, true);
				});
				boolean hidden = context.computeOnClient(client -> client.gui.hud.isHidden());
				context.runOnClient(client -> {
					if (hidden) client.gui.hud.toggle();
					// The HUD is the arena's bar and the walker's hotbar, not the advancement toast; the notice badge is cropped off.
					client.gui.toastManager().clear();
					client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
				});
				Pictures.shoot(context, connection, "floor_is_lava");
				context.runOnClient(client -> {
					client.options.setCameraType(CameraType.FIRST_PERSON);
					if (hidden) client.gui.hud.toggle();
				});
			}
		}
		System.out.println("[lava-walker test] PASSED FloorIsLavaPlays");
	}

	/** Where to stand at the lava's edge, and which way open lava runs from it. */
	private record Start(BlockPos at, Direction facing) {}

	/**
	 * Solid ground at the lava's height with room to stand on it, beside a straight run of open
	 * lava at least as long as the walk: the one nearest the middle, so the shot is not at the wall,
	 * but not beside the exit portal that stands there.
	 */
	private static Start shore(ServerLevel level, Footprint area, int y) {
		int middleX = (area.minX() + area.maxX()) / 2;
		int middleZ = (area.minZ() + area.maxZ()) / 2;
		Start best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (int x = area.minX() + 2; x < area.maxX() - 2; x++) {
			for (int z = area.minZ() + 2; z < area.maxZ() - 2; z++) {
				BlockPos at = new BlockPos(x, y, z);
				BlockState under = level.getBlockState(at);
				if (!under.isSolidRender() || !level.getBlockState(at.above()).isAir() || !level.getBlockState(at.above(2)).isAir()) continue;
				for (Direction facing : Direction.Plane.HORIZONTAL) {
					int distance = Math.abs(x - middleX) + Math.abs(z - middleZ);
					// Clear of the exit portal in the middle, which would stand in front of the walker.
					if (distance < 8 || !openLava(level, area, at, facing)) continue;
					if (distance < bestDistance) {
						best = new Start(at, facing);
						bestDistance = distance;
					}
				}
			}
		}
		return best;
	}

	private static boolean openLava(ServerLevel level, Footprint area, BlockPos from, Direction facing) {
		for (int step = 1; step <= OUT + 2; step++) {
			BlockPos spot = from.relative(facing, step);
			if (!area.containsBlock(spot.getX(), spot.getZ())) return false;
			for (int side = -2; side <= 2; side++) {
				BlockPos beside = spot.relative(facing.getClockWise(), side);
				if (!level.getFluidState(beside).isSourceOfType(Fluids.LAVA)) return false;
				if (!level.getBlockState(beside.above()).isAir() || !level.getBlockState(beside.above(2)).isAir()) return false;
			}
		}
		return true;
	}

	private static int layer(TestServerContext server) {
		return server.computeOnServer(s -> arena(s).gameData.getIntOr(LAYER, 0));
	}

	private static Arena arena(MinecraftServer server) {
		List<Arena> running = Arenas.running(server);
		return running.isEmpty() ? null : running.getFirst();
	}

	private static void check(boolean holds, String otherwise) {
		if (!holds) throw new AssertionError(otherwise);
	}
}
