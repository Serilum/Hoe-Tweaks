package com.serilum.hoetweaks.util;

import java.util.Iterator;

import com.natamus.collective.functions.BlockFunctions;
import com.natamus.collective.functions.CompareBlockFunctions;
import com.serilum.hoetweaks.config.ConfigHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;

public class Util {
	public static int getHoeRange(ItemStack stack) {
		if (!(stack.getItem() instanceof TieredItem tieredItem)) {
			return ConfigHandler.woodenTierHoeRange;
		}

		Tier tier = tieredItem.getTier();
		if (tier == null) {
			return ConfigHandler.woodenTierHoeRange;
		}
		
		String tierstring = tier.toString().toLowerCase();
		
		int range = ConfigHandler.woodenTierHoeRange;
		if (tier.equals(Tiers.STONE)) {
			range = ConfigHandler.stoneTierHoeRange;
		}
		else if (tier.equals(Tiers.GOLD)) {
			range = ConfigHandler.goldTierHoeRange;
		}
		else if (tier.equals(Tiers.IRON) || tierstring.equals("steel")) {
			range = ConfigHandler.ironTierHoeRange;
		}
		else if (tier.equals(Tiers.DIAMOND)) {
			range = ConfigHandler.diamondTierHoeRange;
		}
		else if (tier.equals(Tiers.NETHERITE) || tierstring.equals("netherite")) {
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
