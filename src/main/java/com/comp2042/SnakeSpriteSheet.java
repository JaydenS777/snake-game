package com.comp2042;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;

/** Source rectangles for the user-approved four-part pixel snake artwork. */
final class SnakeSpriteSheet {
    /** Configured image width. */
    static final int IMAGE_WIDTH = 2172;
    /** Configured image height. */
    static final int IMAGE_HEIGHT = 724;
    /** Configured resource. */
    static final String RESOURCE = "resources/views/res/snake-sprites.png";

    /** Configured head. */
    static final SpriteRegion HEAD = new SpriteRegion(104, 156, 336, 410);
    // The sheet repeats several body links vertically; use one complete straight link.
    /** Configured body. */
    static final SpriteRegion BODY = new SpriteRegion(704, 147, 222, 173);
    /** Configured turn. */
    static final SpriteRegion TURN = new SpriteRegion(1177, 147, 379, 406);
    /** Configured tail. */
    static final SpriteRegion TAIL = new SpriteRegion(1754, 148, 290, 425);

    /**
     * Prevents instantiation of this utility class.
     */
    private SnakeSpriteSheet() {
    }

    /**
     * Resolves the sprite sheet from the application classpath.
     * @return the calculated or created URL
     */
    static URL resourceUrl() {
        return SnakeSpriteSheet.class.getResource("/" + RESOURCE);
    }

    /**
     * Loads and validates the sprite sheet synchronously.
     * @return the calculated or created image
     * @throws IllegalStateException if the sprite resource is missing or cannot be decoded
     */
    static Image load() {
        URL resource = resourceUrl();
        if (resource == null) {
            throw new IllegalStateException("Snake sprite sheet is missing from the application resources.");
        }
        Image image = new Image(resource.toExternalForm(), false);
        if (image.isError()) {
            throw new IllegalStateException("Snake sprite sheet could not be decoded.", image.getException());
        }
        return image;
    }

    /**
     * Creates an unsmoothed cell-sized view of a source sprite rectangle.
     * @param sheet source sprite-sheet image
     * @param region source sprite rectangle
     * @return the calculated or created ImageView
     */
    static ImageView createView(Image sheet, SpriteRegion region) {
        ImageView view = new ImageView(sheet);
        view.setViewport(new Rectangle2D(region.x(), region.y(), region.width(), region.height()));
        view.setFitWidth(GameDimensions.CELL_SIZE);
        view.setFitHeight(GameDimensions.CELL_SIZE);
        view.setPreserveRatio(false);
        view.setSmooth(false);
        return view;
    }

    /**
     * Immutable pixel rectangle identifying one sprite inside the source sheet.
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @param width available width in pixels
     * @param height available height in pixels
     */
    record SpriteRegion(int x, int y, int width, int height) {
        /**
         * Tests whether the positive source rectangle lies wholly within the supplied image dimensions.
         * @param imageWidth source image width in pixels
         * @param imageHeight source image height in pixels
         * @return true if the rectangle has positive area and fits within the image bounds
         */
        boolean fitsInside(int imageWidth, int imageHeight) {
            return x >= 0 && y >= 0 && width > 0 && height > 0
                    && x + width <= imageWidth && y + height <= imageHeight;
        }
    }
}
