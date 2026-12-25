package com.d3games.gameui;

import java.awt.Image;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.ImageIcon;

import com.d3games.engine.map.Direction;
import com.d3games.engine.map.Player;
import com.d3games.toolkit.sprite.SpriteAnimation;
import com.d3games.toolkit.sprite.SpriteBackground;

public class CharacterImage {

	private final Map<Direction, Image> idleFrames = new EnumMap<>(Direction.class);
	private final Map<Direction, SpriteAnimation> walkAnimations = new EnumMap<>(Direction.class);

	public CharacterImage(URL facingDown, URL facingUp, URL facingLeft, URL facingRight) {
		idleFrames.put(Direction.DOWN, getImage(facingDown));
		idleFrames.put(Direction.UP, getImage(facingUp));
		idleFrames.put(Direction.LEFT, getImage(facingLeft));
		idleFrames.put(Direction.RIGHT, getImage(facingRight));
	}

	/** A single-image character (an NPC); its image may have a white background, which is cleared. */
	public CharacterImage(URL facingDown) {
		idleFrames.put(Direction.DOWN, SpriteBackground.clearWhiteBackground(getImage(facingDown)));
	}

	public CharacterImage withWalkAnimation(Direction direction, SpriteAnimation animation) {
		walkAnimations.put(direction, animation);
		return this;
	}

	private static Image getImage(URL imageURL) {
		return new ImageIcon(imageURL).getImage();
	}

	public Image getImage(Player character) {
		return getImage(character.getGaze());
	}

	/** The still frame facing a fixed way, whichever way the character is looking right now. */
	public Image getImage(Direction facing) {
		Image image = idleFrames.get(facing);
		return image != null ? image : idleFrames.get(Direction.DOWN);
	}

	public Image getImage(Player character, long nowMillis, boolean walking) {
		Direction gaze = character.getGaze();
		if (walking) {
			SpriteAnimation animation = walkAnimations.get(gaze);
			if (animation != null)
				return animation.getFrame(nowMillis);
		}
		return getImage(character);
	}

}
