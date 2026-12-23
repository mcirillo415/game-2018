package com.d3games.engine.battle;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SharedExperienceTest {

	@Test
	public void benchedMembersGetHalfAndFaintedOnesNothing() {
		Combatant fighter = new Combatant("Fighter", 10, 5, 0);
		Combatant benched = new Combatant("Benched", 10, 5, 0);
		Combatant fainted = new Combatant("Fainted", 10, 5, 0);
		fainted.setHealth(0);
		benched.setExperience(benched.getExperienceToNextLevel() - 1);
		Party party = new Party(fighter);
		party.add(benched);
		party.add(fainted);
		Combatant enemy = new Combatant("Enemy", 1, 1, 0, 3); // worth 50
		Battle battle = new Battle(party, enemy);
		battle.playerAttack(10);

		assertEquals(50, fighter.getExperience());
		assertEquals(2, benched.getLevel());
		assertEquals(24, benched.getExperience());
		assertEquals(0, fainted.getExperience());
		assertEquals(1, battle.getGrowths().size());
		assertEquals("Leveled up to level 2!", battle.getGrowths().get(0).describe());
	}

	@Test
	public void atLevelScalesStatsWithoutEvolving() {
		Combatant dog = Combatant.atLevel("Angry Dog", 80, 10, 0, 1, 7);
		assertEquals("Angry Dog", dog.getName());
		assertEquals(140, dog.getMaximumHealth());
		assertEquals(28, dog.getAttackPower());
		assertEquals(6, dog.getDefense());
		assertEquals(0, Combatant.atLevel("Wild Dog", 90, 14, 1, 3, 1).getDefense());
	}
}
