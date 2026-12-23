package com.d3games.toolkit.sprite;

import java.awt.Image;
import java.net.URL;

import javax.swing.ImageIcon;

public class SimpleImage {
	
	private Image image;
	
	public SimpleImage(URL imageURL) {
		this.image = new ImageIcon(imageURL).getImage();
	}

	public SimpleImage(Image image) {
		this.image = image;
	}

	public Image getImage() {
		return image;
	}

}
