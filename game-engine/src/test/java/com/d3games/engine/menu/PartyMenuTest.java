package com.d3games.engine.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.GameMessage;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;

public class PartyMenuTest {
	private Combatant starter;
	private Combatant backup;

	@Before
	public void setup() {
		GameManager.getInstance().resetForTesting();
		starter = new Combatant("Starter", 10, 5, 0);
		backup = new Combatant("Backup", 20, 5, 0);
		Party party = new Party(starter);
		party.add(backup);
		GameManager.getInstance().setParty(party);
	}

	@After
	public void cleanup() {
		GameManager.getInstance().resetForTesting();
	}

	@Test
	public void mainMenuPartyOpensMemberStatsScreen() throws GameMessage {
		PartyMenu partyMenu = new PartyMenu(true);
		partyMenu.down();
		try {
			partyMenu.triggerSelected();
			fail("Expected the stats screen to open");
		} catch (Menu opened) {
			assertTrue(opened instanceof MemberStatsMenu);
			assertSame(backup, ((MemberStatsMenu) opened).getMember());
			assertSame(partyMenu, opened.back());
		}
	}

	@Test
	public void makeLeadFromStatsScreenUpdatesPartyLabels() throws Menu {
		PartyMenu partyMenu = new PartyMenu(true);
		MemberStatsMenu backupStats = new MemberStatsMenu(backup);
		try {
			backupStats.triggerSelected();
			fail("Expected a message");
		} catch (GameMessage message) {
			assertEquals("Went with Backup!", message.getMessage());
		}
		assertSame(backup, GameManager.getInstance().getParty().getActive());
		List<String> labels = new ArrayList<String>(partyMenu.getDisplayNames());
		assertEquals("Starter Lv1 10/10", labels.get(0));
		assertEquals("*Backup Lv1 20/20", labels.get(1));
	}

	@Test
	public void battlePartyStillSwitchesDirectly() throws Menu {
		PartyMenu partyMenu = new PartyMenu(false);
		partyMenu.down();
		try {
			partyMenu.triggerSelected();
			fail("Expected a message");
		} catch (GameMessage message) {
			assertSame(backup, GameManager.getInstance().getParty().getActive());
		}
	}
}
