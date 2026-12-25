package com.d3games.engine.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Moves;
import com.d3games.toolkit.menu.Menu;

public class MoveMenusTest {
	private Combatant player;

	@Before
	public void setup() {
		GameManager.getInstance().reset();
		player = GameManager.getInstance().getParty().getActive();
	}

	@After
	public void cleanup() {
		GameManager.getInstance().reset();
	}

	@Test
	public void statsScreenLeadsToSwappingAKnownMoveIntoASlot() {
		player.learnMove(Moves.HOWL);
		MemberStatsMenu stats = new MemberStatsMenu(player);
		stats.down();
		Menu slots = stats.triggerSelected().getMenu();
		slots.down();
		Menu known = slots.triggerSelected().getMenu();
		assertTrue(known.getDisplayNames().contains("Howl"));
		known.up(); // loops round to the last item
		assertSame(Moves.HOWL, ((MovePreview) known).getSelectedMove());
		assertSame(slots, known.triggerSelected().getMenu());
		assertEquals("2. Howl", slots.getDisplayNames().get(1));
		assertTrue(known.getDisplayNames().contains("*Howl"));
		assertSame(stats, slots.back());
	}

	@Test
	public void winningMessageNamesTheMoveLearned() {
		player.setExperience(player.getExperienceToNextLevel() - 1);
		Battle battle = new Battle(GameManager.getInstance().getParty(), new Combatant("E", 1, 1, 0));
		GameManager.getInstance().setBattle(battle);
		String message = new ComboAttack(Collections.nCopies(3, Moves.TACKLE)).trigger().getMessage();
		assertTrue(message, message.contains("Learned Howl! Assign it from the Party menu."));
	}

	@Test
	public void statusMoveFromTheAttackMenuReportsItsEffect() {
		Battle battle = new Battle(GameManager.getInstance().getParty(), new Combatant("E", 10, 1, 0));
		GameManager.getInstance().setBattle(battle);
		String message = new ComboAttack(Collections.nCopies(3, Moves.HOWL)).trigger().getMessage();
		assertEquals("Full Focus! Player's attack rose! E used Tackle!", message);
		assertEquals(10, battle.getEnemy().getHealth());
	}
}
