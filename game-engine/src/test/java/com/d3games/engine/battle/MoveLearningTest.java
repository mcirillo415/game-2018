package com.d3games.engine.battle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

public class MoveLearningTest {

	private static Combatant player() {
		Combatant player = new Combatant("Player", 100, 20, 5);
		player.resetMovesToLearnset();
		return player;
	}

	@Test
	public void levelingUpLearnsAMoveWithoutDisturbingFullSlots() {
		Combatant player = player();
		assertEquals(Arrays.asList(Moves.TACKLE, Moves.POWER_BITE, Moves.QUICK_NIP, Moves.LEECH_BITE), player.getMoves());
		player.gainExperience(player.getExperienceToNextLevel());
		assertTrue(player.getKnownMoves().contains(Moves.HOWL));
		assertFalse(player.getMoves().contains(Moves.HOWL));
	}

	@Test
	public void aFreeSlotIsFilledByTheNextMoveLearned() {
		Combatant dog = new Combatant("Angry Dog", 80, 10, 0);
		dog.resetMovesToLearnset();
		dog.gainExperience(dog.getExperienceToNextLevel());
		assertEquals(Arrays.asList(Moves.BITE, Moves.FLAME_SNAP, Moves.SNARL), dog.getMoves());
	}

	@Test
	public void gainingSeveralLevelsAtOnceLearnsEveryMoveOnTheWay() {
		Combatant player = player();
		player.gainExperience(100 + 125 + 150);
		assertEquals(4, player.getLevel());
		assertTrue(player.getKnownMoves().containsAll(Arrays.asList(Moves.HOWL, Moves.FLAME_SNAP, Moves.WATER_SNAP)));
	}

	@Test
	public void assigningReplacesASlotAndSwapsWhenAlreadyUsable() {
		Combatant player = player();
		player.learnMove(Moves.HOWL);
		player.assignMove(0, Moves.HOWL);
		assertEquals(Arrays.asList(Moves.HOWL, Moves.POWER_BITE, Moves.QUICK_NIP, Moves.LEECH_BITE), player.getMoves());
		assertTrue(player.getKnownMoves().contains(Moves.TACKLE));
		player.assignMove(3, Moves.HOWL);
		assertEquals(Arrays.asList(Moves.LEECH_BITE, Moves.POWER_BITE, Moves.QUICK_NIP, Moves.HOWL), player.getMoves());
	}

	@Test(expected = IllegalArgumentException.class)
	public void unknownMovesCannotBeAssigned() {
		player().assignMove(0, Moves.INFERNO);
	}

	@Test
	public void tiersFollowPower() {
		assertEquals(MoveTier.STATUS, Moves.HOWL.getTier());
		assertEquals(MoveTier.WEAK, Moves.EMBER_NIP.getTier());
		assertEquals(MoveTier.MEDIUM, Moves.WATER_SNAP.getTier());
		assertEquals(MoveTier.STRONG, Moves.AVALANCHE.getTier());
	}

	@Test
	public void statMovesScaleDamageAndCapAndEndWithTheBattle() {
		Combatant player = new Combatant("P", 100, 20, 0);
		Combatant enemy = new Combatant("E", 1000, 20, 0);
		Battle battle = new Battle(new Party(player), enemy);
		assertEquals(" P's attack rose!", battle.playerStatusMove(Moves.KINDLE));
		assertEquals(1.5, battle.getStatMultiplier(player, Stat.ATTACK), 0.0001);
		assertEquals(" P's attack rose!", battle.playerStatusMove(Moves.KINDLE));
		assertEquals(" P's attack can't go any higher!", battle.playerStatusMove(Moves.KINDLE));
		assertEquals(1000, enemy.getHealth());

		battle.playerStatusMove(Moves.SOAK);
		battle.playerAttack(20);
		assertEquals(975, enemy.getHealth());

		battle.playerStatusMove(Moves.ICE_ARMOR);
		battle.playerStatusMove(Moves.SNARL);
		battle.setEnemyMoveSelector((self, opponent) -> Moves.TACKLE);
		battle.enemyAttack();
		assertEquals(100 - 11, player.getHealth()); // 20 / 1.25 / 1.5, rounded

		assertEquals(1.0, new Battle(new Party(player), enemy).getStatMultiplier(player, Stat.ATTACK), 0.0001);
	}

	@Test
	public void healingMoveRestoresHealthAndCuresStatus() {
		Combatant player = new Combatant("P", 100, 20, 0);
		player.setHealth(50);
		player.setStatus(StatusEffect.POISON);
		Battle battle = new Battle(new Party(player), new Combatant("E", 10, 1, 0));
		battle.playerStatusMove(Moves.SHAKE_OFF);
		assertEquals(75, player.getHealth());
		assertEquals(StatusEffect.NONE, player.getStatus());
		player.setHealth(100);
		assertEquals(" But it had no effect.", battle.playerStatusMove(Moves.SHAKE_OFF));
	}

	@Test
	public void enemyStatusMoveDealsNoDamageAndIsDescribed() {
		Combatant player = new Combatant("P", 100, 20, 0);
		Combatant enemy = new Combatant("E", 10, 50, 0);
		Battle battle = new Battle(new Party(player), enemy);
		battle.setEnemyMoveSelector((self, opponent) -> Moves.SNARL);
		battle.enemyAttack();
		assertEquals(100, player.getHealth());
		assertEquals(" E used Snarl! P's attack fell!", battle.describeLastEnemyAction());
	}

	@Test
	public void poisonTicksAfterAStatusMoveAndCanWin() {
		Combatant enemy = new Combatant("E", 1, 1, 0);
		enemy.setStatus(StatusEffect.POISON);
		Battle battle = new Battle(new Party(new Combatant("P", 100, 20, 0)), enemy);
		battle.playerStatusMove(Moves.HOWL);
		assertEquals(BattleState.PLAYER_WON, battle.getState());
	}

	@Test
	public void randomSelectorSkipsHealingAtFullHealth() {
		Combatant dog = new Combatant("Dog", 100, 20, 0);
		dog.setMoves(Arrays.asList(Moves.SOOTHE, Moves.BITE));
		for (int i = 0; i < 50; i++)
			assertEquals(Moves.BITE, new RandomMoveSelector().selectMove(dog, dog));
	}
}
