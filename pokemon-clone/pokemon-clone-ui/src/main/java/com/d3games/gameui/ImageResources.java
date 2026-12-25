package com.d3games.gameui;

import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import com.d3games.engine.map.DialogueNPC;
import com.d3games.engine.map.Direction;
import com.d3games.engine.map.HealerNPC;
import com.d3games.engine.map.NPC;
import com.d3games.engine.map.Player;
import com.d3games.engine.map.QuestNPC;
import com.d3games.engine.map.ShopNPC;
import com.d3games.engine.map.TransitNPC;
import com.d3games.toolkit.sprite.SimpleImage;
import com.d3games.toolkit.sprite.SpriteAnimation;
import com.d3games.toolkit.sprite.SpriteBackground;

public class ImageResources {

	private static Map<Class<?>, CharacterImage> characterImages = new HashMap<>();
	static {
		put(NPC.class, new CharacterImage(getURL("characters/npc/dog.png")));
		put(ShopNPC.class, new CharacterImage(getURL("characters/npc/shopkeeper.png")));
		put(DialogueNPC.class, new CharacterImage(getURL("characters/npc/villager.png")));
		put(QuestNPC.class, new CharacterImage(getURL("characters/npc/villager.png")));
		put(TransitNPC.class, new CharacterImage(getURL("characters/npc/conductor.png")));
		put(HealerNPC.class, new CharacterImage(getURL("characters/npc/healer.png")));

		CharacterImage playerImage = new CharacterImage(
				getURL("characters/player/playerFront.png"), getURL("characters/player/playerBack.png"),
				getURL("characters/player/playerLeft.png"), getURL("characters/player/playerRight.png"));
		playerImage
				.withWalkAnimation(Direction.DOWN, SpriteAnimation.fromSheet(
						getURL("characters/player/animations/playerFrontWalk.png"), 50, 120))
				.withWalkAnimation(Direction.UP, SpriteAnimation.fromSheet(
						getURL("characters/player/animations/playerBackWalk.png"), 50, 120))
				.withWalkAnimation(Direction.LEFT, SpriteAnimation.fromSheet(
						getURL("characters/player/animations/playerLeftWalk.png"), 50, 120))
				.withWalkAnimation(Direction.RIGHT, SpriteAnimation.fromSheet(
						getURL("characters/player/animations/playerRightWalk.png"), 50, 120));
		put(Player.class, playerImage);
	}
	private static Map<EnemyType, SimpleImage> battleEnemyImages = new HashMap<>();
	static {
		for (EnemyType enemyType : EnemyType.values())
			battleEnemyImages.put(enemyType, new SimpleImage(SpriteBackground.clearWhiteBackground(
					new SimpleImage(getURL(enemyType.getImagePath())).getImage())));
	}
	
	private static final Image BOULDER = new SimpleImage(getURL("characters/boulder.png")).getImage();

	private static final Map<Direction, SpriteAnimation> BIKE = new HashMap<>();
	static {
		SpriteAnimation front = bike("bikeFront.png");
		BIKE.put(Direction.DOWN, front);
		BIKE.put(Direction.UP, front);
		BIKE.put(Direction.LEFT, bike("bikeLeft.png"));
		BIKE.put(Direction.RIGHT, bike("bikeRight.png"));
	}

	private static SpriteAnimation bike(String fileName) {
		return SpriteAnimation.fromSheet(getURL("characters/player/animations/" + fileName), 50, 60);
	}

	/** The bike alone, to be drawn over the player's legs. */
	public static Image getBikeImage(Direction facing, long nowMillis, boolean moving) {
		return BIKE.get(facing).getFrame(moving ? nowMillis : 0);
	}

	public static Image getBoulderImage() {
		return BOULDER;
	}

	private static URL getURL(String imagePath) {
		return ImageResources.class.getResource(imagePath);
	}
	
	public static void put(Class<? extends Player> clazz, CharacterImage image) {
		characterImages.put(clazz, image);
	}
	
	/** A character standing on the map. Trainers look like the dog you will face in their battle. */
	public static Image getMapImage(Player character) {
		if (character.getClass() == NPC.class && ((NPC) character).initiatesBattle()) {
			TrainerType trainer = TrainerType.forRoomId(character.getMap().getId());
			if (trainer != null)
				return getBattleEnemyImage(trainer.getSpriteType());
		}
		return getImage(character);
	}

	public static Image getImage(Player player) {
		return characterImages.get(player.getClass()).getImage(player);
	}

	public static Image getImage(Player player, Direction facing) {
		return characterImages.get(player.getClass()).getImage(facing);
	}

	public static Image getImage(Player player, long nowMillis, boolean walking) {
		return characterImages.get(player.getClass()).getImage(player, nowMillis, walking);
	}

	public static Image getBattleEnemyImage(EnemyType enemyType) {
		return battleEnemyImages.get(enemyType).getImage();
	}

}
