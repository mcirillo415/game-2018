package com.d3games.engine.battle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

public class SmartMoveSelectorTest {
	private final Combatant self = new Combatant("Trainer", 100, 10, 0);
	private final Combatant opponent = new Combatant("Dog", 100, 10, 0);

	@Test
	public void prefersTheSuperEffectiveMove() {
		opponent.setElementType(ElementType.ICE);
		self.setMoves(Arrays.asList(Moves.TACKLE, Moves.FLAME_SNAP));
		for (int i = 0; i < 100; i++)
			assertEquals(Moves.FLAME_SNAP, new SmartMoveSelector().selectMove(self, opponent));
	}

	@Test
	public void healsWhenHurtButNotWhenHealthy() {
		self.setMoves(Arrays.asList(Moves.TACKLE, Moves.SOOTHE));
		for (int i = 0; i < 100; i++)
			assertEquals(Moves.TACKLE, new SmartMoveSelector().selectMove(self, opponent));
		self.setHealth(20);
		for (int i = 0; i < 100; i++)
			assertEquals(Moves.SOOTHE, new SmartMoveSelector().selectMove(self, opponent));
	}

	@Test
	public void raisesItsStatsAtMostTwice() {
		self.setMoves(Arrays.asList(Moves.QUICK_NIP, Moves.HOWL));
		SmartMoveSelector selector = new SmartMoveSelector();
		int howls = 0;
		for (int i = 0; i < 50; i++)
			if (selector.selectMove(self, opponent) == Moves.HOWL)
				howls++;
		assertEquals(2, howls);
	}

	@Test
	public void doesNotInflictAStatusTwice() {
		self.setMoves(Arrays.asList(Moves.TACKLE, Moves.TOXIC_HOWL));
		opponent.setStatus(StatusEffect.BURN);
		for (int i = 0; i < 100; i++)
			assertTrue(new SmartMoveSelector().selectMove(self, opponent) == Moves.TACKLE);
	}
}
