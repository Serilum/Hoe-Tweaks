package com.serilum.hoetweaks.util;

import com.serilum.collective.functions.BlockFunctions;
import com.serilum.collective.functions.CompareBlockFunctions;
import com.serilum.hoetweaks.config.ConfigHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;

import java.util.Iterator;

public class Util {
	public static int getHoeRange(Level level, ItemStack hoeStack) {
		Identifier resourceLocation = level.registryAccess().lookupOrThrow(Registries.ITEM).getKey(hoeStack.getItem());
		if (resourceLocation == null) {
			return ConfigHandler.woodenTierHoeRange;
		}

		String itemPath = resourceLocation.getPath();

		int range = ConfigHandler.woodenTierHoeRange;
		if (itemPath.startsWith("stone")) {
			range = ConfigHandler.stoneTierHoeRange;
		}
		else if (itemPath.startsWith("copper")) {
			range = ConfigHandler.copperTierHoeRange;
		}
		else if (itemPath.startsWith("gold")) {
			range = ConfigHandler.goldTierHoeRange;
		}
		else if (itemPath.startsWith("iron") || itemPath.startsWith("steel")) {
			range = ConfigHandler.ironTierHoeRange;
		}
		else if (itemPath.startsWith("diamond")) {
			range = ConfigHandler.diamondTierHoeRange;
		}
		else if (itemPath.startsWith("netherite")) {
			range = ConfigHandler.netheriteTierHoeRange;
		}
		
		return range;
	}
	
	public static int processSoilGetDamage(Level level, BlockPos pos, int range, Block blocktoset, boolean checkforfarmland) {
		int damage = 0;
		
		Iterator<BlockPos> blockstotill = BlockPos.betweenClosedStream(pos.getX()-range, pos.getY(), pos.getZ()-range, pos.getX()+range, pos.getY(), pos.getZ()+range).iterator();
		while(blockstotill.hasNext()) {
			BlockPos apos = blockstotill.next();
			Block ablock = level.getBlockState(apos).getBlock();
			if (!checkforfarmland && !CompareBlockFunctions.isDirtBlock(ablock)) {
				continue;
			}
			else if (checkforfarmland && !ablock.equals(Blocks.FARMLAND)) {
				continue;
			}
			
			BlockPos posabove = apos.above();
			Block blockabove = level.getBlockState(posabove).getBlock();
			if (blockabove instanceof BushBlock) {
				BlockFunctions.dropBlock(level, posabove);
			}
			else if (!blockabove.equals(Blocks.AIR)) {
				continue;
			}
			
			level.setBlock(apos, blocktoset.defaultBlockState(), 3);
			damage += 1;
		}
		
		return damage;
	}
}
