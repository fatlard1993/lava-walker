package justfatlard.lava_walker.gametest;

import justfatlard.lava_walker.LavaWalker;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * A mob wearing Lava Walker only paves where mobs may change the world.
 *
 * <p>Vanilla's Frost Walker asks the mob_griefing rule before a mob's boots freeze anything (26.4),
 * and Lava Walker works like Frost Walker, so it asks too. A zombie in the boots is walked a
 * step along a stone path in a lava pool with the rule off, and again in a fresh pool with it on: cobblestone only the
 * second time. The second pool is also what shows the first could have been paved at all.
 */
public final class MobsAskFirst implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			world.getConnection().waitForChunksRender();
			server.runOnServer(s -> s.setDifficulty(Difficulty.NORMAL, true));

			int off = paved(context, server, false, 0);
			if (off != 0) throw new AssertionError("a zombie in Lava Walker boots paved " + off + " lava with mob_griefing off");
			int on = paved(context, server, true, 10);
			if (on == 0) throw new AssertionError("a zombie in Lava Walker boots paved no lava with mob_griefing on");
		}
	}

	/** A 5x5 lava pool walled in stone, a zombie in the boots walked a step along a stone path through it; how much became cobblestone. */
	private static int paved(ClientGameTestContext context, TestServerContext server, boolean griefing, int along) {
		BlockPos[] middle = new BlockPos[1];
		server.runOnServer(s -> {
			ServerLevel level = s.overworld();
			level.getGameRules().set(GameRules.MOB_GRIEFING, griefing, s);
			ServerPlayer player = s.getPlayerList().getPlayers().get(0);
			BlockPos centre = player.blockPosition().offset(8 + along, 6, 0);
			middle[0] = centre;
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -3; dz <= 3; dz++) {
					level.setBlock(centre.offset(dx, -2, dz), Blocks.STONE.defaultBlockState(), 2);
					boolean rim = Math.abs(dx) == 3 || Math.abs(dz) == 3;
					boolean path = dz == 0 && (dx == 0 || dx == 1);
					level.setBlock(centre.offset(dx, -1, dz), (rim || path ? Blocks.STONE : Blocks.LAVA).defaultBlockState(), 2);
				}
			}
			// Penned on a two-stone path by barriers at its sides, so it neither wanders into the lava
			// nor walks the test; the lava at the corners is still within reach of the boots.
			BlockPos next = centre.east();
			for (BlockPos side : new BlockPos[] {centre.north(), centre.south(), centre.west(), next.north(), next.south(), next.east()}) {
				level.setBlock(side, Blocks.BARRIER.defaultBlockState(), 2);
				level.setBlock(side.above(), Blocks.BARRIER.defaultBlockState(), 2);
			}
			Zombie mob = new Zombie(EntityTypes.ZOMBIE, level);
			mob.snapTo(centre.getX() + 0.5, centre.getY(), centre.getZ() + 0.5, 0, 0);
			mob.setPersistenceRequired();
			ItemStack boots = new ItemStack(Items.LEATHER_BOOTS);
			boots.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(LavaWalker.LAVA_WALKER), 1);
			mob.setItemSlot(EquipmentSlot.FEET, boots);
			level.addFreshEntity(mob);
		});
		// Settled, then one step along the path: the boots work as a mob walks, block by block.
		context.waitTicks(5);
		server.runOnServer(s -> {
			for (Zombie z : s.overworld().getEntitiesOfClass(Zombie.class, new net.minecraft.world.phys.AABB(middle[0]).inflate(3))) {
				z.snapTo(middle[0].getX() + 1.5, middle[0].getY(), middle[0].getZ() + 0.5, 0, 0);
			}
		});
		context.waitTicks(5);
		int[] cobble = {0};
		server.runOnServer(s -> {
			ServerLevel level = s.overworld();
			for (int dx = -2; dx <= 3; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					if (level.getBlockState(middle[0].offset(dx, -1, dz)).is(Blocks.COBBLESTONE)) cobble[0]++;
				}
			}
			level.getEntitiesOfClass(Zombie.class, new net.minecraft.world.phys.AABB(middle[0]).inflate(3)).forEach(z -> z.discard());
		});
		return cobble[0];
	}
}
