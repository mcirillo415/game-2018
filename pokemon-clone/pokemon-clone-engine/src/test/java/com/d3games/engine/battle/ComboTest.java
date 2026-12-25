package com.d3games.engine.battle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.menu.ComboAttack;

public class ComboTest {
	private final GameManager game = GameManager.getInstance();
	private Combatant player;
	private Combatant enemy;

	@Before
	public void setup() {
		game.reset();
		player = new Combatant("P", 1000, 100, 0);
		enemy = new Combatant("E", 100000, 100, 20);
		game.setParty(new Party(player));
		game.setBattle(new Battle(game.getParty(), enemy));
	}

	@After
	public void cleanup() {
		game.reset();
	}

	private static Combo combo(Move... moves) {
		return new Combo(Arrays.asList(moves));
	}

	private static String use(Move... moves) {
		return new ComboAttack(Arrays.asList(moves)).trigger().getMessage();
	}

	private void enemyUses(Move move) {
		game.getBattle().setEnemyMoveSelector((self, opponent) -> move);
	}

	private int enemyLost() {
		return enemy.getMaximumHealth() - enemy.getHealth();
	}

	@Test
	public void everyMixOfKindsIsItsOwnCombo() {
		Move[] kinds = { Moves.BITE, Moves.HOWL, Moves.GUARD };
		Set<Combo.Type> types = new HashSet<Combo.Type>();
		for (Move a : kinds)
			for (Move b : kinds)
				for (Move c : kinds) {
					Combo combo = combo(a, b, c);
					types.add(combo.getType());
					assertEquals("Order doesn't matter", combo.getType(), combo(c, a, b).getType());
					assertFalse(combo.describe().isEmpty());
				}
		types.add(combo(Moves.BITE, Moves.TACKLE, Moves.BITE).getType());
		assertEquals(Combo.Type.values().length, types.size());
	}

	@Test
	public void threeOfTheSameHitHarderWithABetterChanceOfTheSideEffect() {
		Move hit = combo(Moves.FLAME_SNAP, Moves.FLAME_SNAP, Moves.FLAME_SNAP).getHits().get(0);
		assertTrue(hit.getDamageMultiplier() > Moves.FLAME_SNAP.getDamageMultiplier());
		assertTrue(hit.getStatusChance() > Moves.FLAME_SNAP.getStatusChance());
		assertEquals(StatusEffect.BURN, hit.getInflictedStatus());
	}

	@Test
	public void statusMovesTradeDamageForCertainty() {
		Combo infused = combo(Moves.BITE, Moves.BITE, Moves.SMOLDER);
		Combo hex = combo(Moves.BITE, Moves.SMOLDER, Moves.SMOLDER);
		Combo focus = combo(Moves.SMOLDER, Moves.SMOLDER, Moves.SMOLDER);
		assertTrue(infused.getHits().get(0).getDamageMultiplier() > hex.getHits().get(0).getDamageMultiplier());
		assertTrue(infused.getEffects().get(0).getChance() < hex.getEffects().get(0).getChance());
		assertEquals(1, focus.getEffects().get(0).getChance(), 0);
		assertTrue(focus.getHits().isEmpty());
	}

	@Test
	public void matchingTypesSetTheCombosType() {
		assertEquals(ElementType.FIRE, combo(Moves.BITE, Moves.FLAME_SNAP, Moves.SMOLDER).getElementType());
		assertEquals("A tie goes to the first strike", ElementType.WATER,
				combo(Moves.WATER_SNAP, Moves.FLAME_SNAP, Moves.GUARD).getElementType());
	}

	@Test
	public void flurryIgnoresDefense() {
		enemyUses(Moves.HOWL);
		use(Moves.BITE, Moves.TACKLE, Moves.BITE);
		assertEquals(120, enemyLost());
	}

	@Test
	public void repeatingAComboWearsItDownUntilSomethingElseIsUsed() {
		enemyUses(Moves.HOWL);
		use(Moves.BITE, Moves.BITE, Moves.BITE);
		assertEquals(120, enemyLost()); // 140, less 20 defense
		assertTrue(game.getBattle().combine(Collections.nCopies(3, Moves.BITE)).isTired());
		use(Moves.BITE, Moves.BITE, Moves.BITE);
		assertEquals(120 + 99, enemyLost());
		use(Moves.TACKLE, Moves.TACKLE, Moves.GUARD);
		assertFalse(game.getBattle().combine(Collections.nCopies(3, Moves.BITE)).isTired());
	}

	@Test
	public void guardsSoftenOnlyTheNextHit() {
		enemyUses(Moves.TACKLE);
		String message = use(Moves.GUARD, Moves.GUARD, Moves.GUARD);
		assertTrue(message, message.contains("blocked"));
		assertEquals(980, player.getHealth());
		game.getBattle().enemyAttack();
		assertEquals(880, player.getHealth());
	}

	@Test
	public void counterHitsBackOnlyWhenAttacked() {
		enemyUses(Moves.TACKLE);
		use(Moves.BITE, Moves.GUARD, Moves.GUARD);
		assertEquals(960, player.getHealth());
		assertEquals(110, enemyLost());
		enemyUses(Moves.HOWL);
		String message = use(Moves.TACKLE, Moves.GUARD, Moves.GUARD);
		assertTrue(message, message.endsWith("There was nothing to counter."));
		assertEquals(110, enemyLost());
	}

	@Test
	public void aFlurryOnlyLetsPoisonHurtOnce() {
		enemyUses(Moves.HOWL);
		enemy.setStatus(StatusEffect.POISON);
		use(Moves.BITE, Moves.TACKLE, Moves.BITE);
		assertEquals(120 + enemy.getMaximumHealth() / 8, enemyLost());
	}

	@Test
	public void eachHealInABattleIsWeakerThanTheLast() {
		enemyUses(Moves.HOWL);
		player.setHealth(1);
		use(Moves.SOOTHE, Moves.SOOTHE, Moves.BITE);
		int first = player.getHealth() - 1;
		assertEquals(350, first);
		// A different combo, so that only the healing has worn off and not the combo itself.
		Combo next = game.getBattle().combine(Arrays.asList(Moves.SOOTHE, Moves.SOOTHE, Moves.TACKLE));
		assertFalse(next.isTired());
		assertTrue("The preview shows it", next.describe().toString().contains("heals 26%"));
		player.setHealth(1);
		use(Moves.SOOTHE, Moves.SOOTHE, Moves.TACKLE);
		assertEquals(262, player.getHealth() - 1);
		game.setBattle(new Battle(game.getParty(), enemy));
		assertEquals("Only for that battle", 1, game.getBattle().getHealingStrength(player), 0);
	}

	@Test
	public void enemyHealingWearsOffToo() {
		enemyUses(Moves.SOOTHE);
		enemy.setHealth(1);
		game.getBattle().enemyAttack();
		assertEquals(35001, enemy.getHealth());
		game.getBattle().enemyAttack();
		assertEquals(35001 + 26250, enemy.getHealth());
	}

	@Test
	public void winningWithACounterCountsAsAWin() {
		enemy.setHealth(1);
		enemyUses(Moves.TACKLE);
		String message = use(Moves.BITE, Moves.GUARD, Moves.GUARD);
		assertTrue(message, message.contains("E fainted! You gained"));
		assertEquals(BattleState.PLAYER_WON, game.getBattle().getState());
	}
}
