package justfatlard.lava_walker.integration;

import java.util.List;

import justfatlard.lava_walker.LavaWalker;
import justfatlard.pvp_dimensions.api.ArenaRule;
import justfatlard.pvp_dimensions.api.GameRun;
import justfatlard.pvp_dimensions.api.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A rule for PvP Dimensions: lava comes up through the ground a layer at a time, and the way to
 * stay standing is to climb, or to walk it with Lava Walker. Loaded only beside PvP Dimensions,
 * through its pvp-dimensions-rule entrypoint.
 */
public final class FloorIsLava implements ArenaRule {
	static final Setting.Number EVERY = new Setting.Number("lava-walker:rise_every", "Lava rises every",
		"How long the lava keeps still before it comes up another block", 30, 10, 120, 5, "seconds");
	static final Setting.Number HIGHEST = new Setting.Number("lava-walker:rise_to", "Lava stops",
		"How many blocks above the middle of the ground the lava stops at", 24, 4, 64, 4, "blocks up");
	static final Setting.Toggle BOOTS = new Setting.Toggle("lava-walker:boots", "Lava Walker boots",
		"Everyone is set down in iron boots with Lava Walker, where their feet are bare", true);

	/** The y the lava has filled up to, kept with the arena so a restart picks up where it was. */
	private static final String LAYER = "lava-walker:layer";
	private static final String WAITED = "lava-walker:waited";
	/** How far under the middle of the ground the lava starts, so the first rise fills the low ground first. */
	private static final int START_BELOW = 6;

	@Override
	public String id() {
		return "lava-walker:floor_is_lava";
	}

	@Override
	public String name() {
		return "The floor is lava";
	}

	@Override
	public String about() {
		return "Lava comes up through the ground a block at a time: climb, or walk it";
	}

	@Override
	public List<Setting> settings() {
		return List.of(EVERY, HIGHEST, BOOTS);
	}

	@Override
	public void begin(GameRun run) {
		run.data().putInt(LAYER, run.center().getY() - START_BELOW);
		run.data().putInt(WAITED, 0);
		run.tell("The floor is lava: it rises a block every " + run.number(EVERY) + " seconds");
	}

	@Override
	public void joined(GameRun run, ServerPlayer player) {
		if (!run.toggle(BOOTS)) return;
		var enchantment = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(LavaWalker.LAVA_WALKER);
		if (enchantment.isEmpty()) return;
		ItemStack worn = player.getItemBySlot(EquipmentSlot.FEET);
		if (EnchantmentHelper.getItemEnchantmentLevel(enchantment.get(), worn) > 0) return;
		ItemStack boots = new ItemStack(Items.IRON_BOOTS);
		boots.enchant(enchantment.get(), 1);
		player.setItemSlot(EquipmentSlot.FEET, boots);
		// Whatever was on their feet, a kit's or their own, goes into the pack, not away.
		if (!worn.isEmpty()) player.getInventory().placeItemBackInInventory(worn, Prediction.SERVER_ONLY);
	}

	@Override
	public void tick(GameRun run) {
		int layer = run.data().getIntOr(LAYER, run.center().getY() - START_BELOW);
		int top = run.center().getY() + run.number(HIGHEST);
		if (layer >= top) return;
		int waited = run.data().getIntOr(WAITED, 0) + 1;
		int every = run.number(EVERY);
		if (waited == every - 5) {
			for (ServerPlayer player : run.players()) player.sendOverlayMessage(Component.literal("The lava rises in 5 seconds"));
		}
		if (waited < every) {
			run.data().putInt(WAITED, waited);
			return;
		}
		run.data().putInt(WAITED, 0);
		run.data().putInt(LAYER, layer + 1);
		fill(run, layer + 1);
		if (layer + 1 == top) run.tell("The lava has come as high as it comes");
	}

	/** Every open space at this height on the ground becomes lava; whatever stands there stays. */
	private static void fill(GameRun run, int y) {
		ServerLevel level = run.level();
		BlockState lava = Blocks.LAVA.defaultBlockState();
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		for (int east = 0; east < run.width(); east++) {
			for (int south = 0; south < run.width(); south++) {
				BlockPos spot = run.at(east, y, south);
				at.set(spot);
				BlockState there = level.getBlockState(at);
				if (there.canBeReplaced() && !there.is(Blocks.LAVA)) level.setBlock(at, lava, Block.UPDATE_CLIENTS);
			}
		}
	}
}
