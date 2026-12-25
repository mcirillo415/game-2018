package com.d3games.engine.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.util.Collections;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.engine.item.ItemType;

/** Each way of spending a turn gets the same answer from the enemy. */
public class EnemyTurnTest {
	private final GameManager game = GameManager.getInstance();
	private Combatant lead;
	private Combatant backup;

	@Before
	public void setup() {
		game.reset();
		lead = new Combatant("Lead", 50, 5, 0);
		backup = new Combatant("Backup", 50, 5, 0);
		Party party = new Party(lead);
		party.add(backup);
		game.setParty(party);
	}

	@After
	public void cleanup() {
		game.reset();
	}

	private void fight(int enemyAttack) {
		game.setBattle(new Battle(game.getParty(), new Combatant("Foe", 1000, enemyAttack, 0)));
	}

	@Test
	public void potionInBattleIsAnswered() {
		fight(10);
		lead.setHealth(20);
		assertEquals("Used a Potion on Lead! Restored 20 HP. Foe used Tackle!",
				new HealTargetItem(lead).trigger().getMessage());
		assertEquals(30, lead.getHealth());
	}

	@Test
	public void potionOutsideBattleIsNot() {
		lead.setHealth(20);
		assertEquals("Used a Potion on Lead! Restored 20 HP.", new HealTargetItem(lead).trigger().getMessage());
	}

	@Test
	public void reviveInBattleIsAnswered() {
		fight(10);
		backup.setHealth(0);
		assertEquals("Backup was revived with 25 HP! Foe used Tackle!",
				new ReviveTargetItem(backup).trigger().getMessage());
		assertEquals(40, lead.getHealth());
	}

	@Test
	public void switchedInMemberTakesTheHit() {
		fight(10);
		assertEquals("Went with Backup! Foe used Tackle!", new SwitchToMemberItem(backup).trigger().getMessage());
		assertEquals(40, backup.getHealth());
		assertEquals(50, lead.getHealth());
	}

	@Test
	public void missedCatchIsAnswered() {
		fight(0);
		game.getInventory().setCount(ItemType.POKEBALL, 200);
		String message;
		do {
			fight(0);
			message = new CatchItem().trigger().getMessage();
			while (game.getParty().getMembers().size() > 2)
				game.getParty().remove(game.getParty().getMembers().get(2));
		} while (message.startsWith("Gotcha"));
		assertEquals("The Pokeball missed! Foe broke free! Foe used Tackle!", message);
	}

	@Test
	public void faintingAndLosingAreReported() {
		fight(100);
		assertEquals("Triple Tackle! Foe used Tackle! Lead fainted! Backup was sent out!",
				new ComboAttack(Collections.nCopies(3, lead.getMoves().get(0))).trigger().getMessage());
		assertSame(backup, game.getBattle().getPlayer());
		assertEquals("Triple Tackle! Foe used Tackle! Backup was defeated!",
				new ComboAttack(Collections.nCopies(3, backup.getMoves().get(0))).trigger().getMessage());
	}
}
