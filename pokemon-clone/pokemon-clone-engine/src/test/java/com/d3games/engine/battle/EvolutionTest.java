package com.d3games.engine.battle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;

import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.menu.ComboAttack;

public class EvolutionTest {

	private static Combatant angryDog(int level) {
		Combatant dog = new Combatant("Angry Dog", 80, 10, 0, level);
		dog.setElementType(ElementType.FIRE);
		dog.resetMovesToLearnset();
		return dog;
	}

	private static void levelUp(Combatant combatant) {
		combatant.gainExperience(combatant.getExperienceToNextLevel() - combatant.getExperience());
	}

	@Test
	public void evolvesAtItsLevelWithStatsBeyondANormalLevelUp() {
		Combatant dog = angryDog(3);
		levelUp(dog);
		assertEquals("Angry Dog", dog.getName());
		assertEquals(90, dog.getMaximumHealth());

		List<Move> movesBefore = dog.getMoves();
		levelUp(dog);
		assertEquals("Hellhound", dog.getName());
		assertEquals(90 + 10 + 20, dog.getMaximumHealth());
		assertEquals(dog.getMaximumHealth(), dog.getHealth());
		assertEquals(13 + 3 + 8, dog.getAttackPower());
		assertEquals(1 + 1 + 1, dog.getDefense());
		assertEquals(movesBefore, dog.getMoves());
		assertEquals(ElementType.FIRE, dog.getElementType());
	}

	@Test
	public void evolvedFormKeepsLearningAndDoesNotEvolveAgain() {
		Combatant dog = angryDog(4);
		for (int i = 0; i < 4; i++)
			levelUp(dog);
		assertEquals("Hellhound", dog.getName());
		assertTrue(dog.getKnownMoves().contains(Moves.FLAME_BITE));
		assertTrue(dog.getKnownMoves().contains(Moves.INFERNO));
		assertNull(Evolution.of("Hellhound"));
	}

	@Test
	public void oneAlreadyPastTheLevelEvolvesOnItsNextLevelUp() {
		Combatant dog = angryDog(7);
		levelUp(dog);
		assertEquals("Hellhound", dog.getName());
	}

	@Test
	public void everyEvolutionRaisesEveryStat() {
		for (Evolution evolution : Evolution.all()) {
			assertTrue(evolution.getHealthGain() > 0);
			assertTrue(evolution.getAttackGain() > 0);
			assertTrue(evolution.getDefenseGain() > 0);
		}
	}

	@Test
	public void winningRecordsTheEvolutionForTheUiToShow() {
		GameManager.getInstance().reset();
		try {
			Combatant dog = angryDog(4);
			dog.setExperience(dog.getExperienceToNextLevel() - 1);
			GameManager.getInstance().setParty(new Party(dog));
			Battle battle = new Battle(GameManager.getInstance().getParty(), new Combatant("E", 1, 1, 0));
			GameManager.getInstance().setBattle(battle);
			String message = new ComboAttack(Collections.nCopies(3, Moves.BITE)).trigger().getMessage();
			assertTrue(message, message.contains("Learned Flame Bite!"));
			assertTrue(battle.getGrowths().get(0).isEvolved());
			assertEquals("Angry Dog", battle.getGrowths().get(0).getNameBefore());
		} finally {
			GameManager.getInstance().reset();
		}
	}
}
