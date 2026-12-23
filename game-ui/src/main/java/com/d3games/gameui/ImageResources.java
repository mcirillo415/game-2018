package com.d3games.gameui;

import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import com.d3games.engine.map.DialogueNPC;
import com.d3games.engine.map.Direction;
import com.d3games.engine.map.Door;
import com.d3games.engine.map.HealerNPC;
import com.d3games.engine.map.ItemPickup;
import com.d3games.engine.map.NPC;
import com.d3games.engine.map.Obstacle;
import com.d3games.engine.map.Player;
import com.d3games.engine.map.ShopNPC;
import com.d3games.engine.map.Space;
import com.d3games.engine.map.Unit;
import com.d3games.engine.map.WildGrass;
import com.d3games.toolkit.sprite.SimpleImage;
import com.d3games.toolkit.sprite.SpriteAnimation;
import com.d3games.toolkit.sprite.SpriteBackground;

public class ImageResources {

	private static Map<Class<?>, SimpleImage> simpleImages = new HashMap<>();
	static {
		put(Space.class, "grass.png");
		put(Door.class, "door.png");
		put(Obstacle.class, "brick.png");
		put(WildGrass.class, "wildGrass.png");
		put(ItemPickup.class, "itemPickup.png");
	}
	private static Map<Class<?>, CharacterImage> characterImages = new HashMap<>();
	static {
		put(NPC.class, new CharacterImage(getURL("characters/npc/dog.png")));
		put(ShopNPC.class, new CharacterImage(getURL("characters/npc/shopkeeper.png")));
		put(DialogueNPC.class, new CharacterImage(getURL("characters/npc/villager.png")));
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
	
	private static void put(Class<? extends Unit> clazz, String imagePath) {
		put(clazz, new SimpleImage(getURL(imagePath)));
	}
	
	private static URL getURL(String imagePath) {
		return ImageResources.class.getResource(imagePath);
	}
	
	public static void put(Class<? extends Unit> clazz, SimpleImage image) {
		simpleImages.put(clazz, image);
	}
	
	public static void put(Class<? extends Player> clazz, CharacterImage image) {
		characterImages.put(clazz, image);
	}
	
	public static Image getImage(Unit space) {
		return simpleImages.get(space.getClass()).getImage();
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
