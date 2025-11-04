package com.flappy;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class SpikePair {
    private final Texture topTex;
    private final Texture bottomTex;
    private final float WORLD_W, WORLD_H;

    public float width = 90f;
    public float speed = 200f;
    public float gapMin = 160f;
    public float gapMax = 220f;
    public float minMargin = 40f;

    public float x;
    private float topY, topH;
    private float botY, botH;
    public boolean scored = false;

    private final Rectangle topBounds = new Rectangle();
    private final Rectangle botBounds = new Rectangle();

    public SpikePair(Texture topTex, Texture bottomTex, float startX, float worldW, float worldH) {
        this.topTex = topTex;
        this.bottomTex = bottomTex;
        this.x = startX;
        this.WORLD_W = worldW;
        this.WORLD_H = worldH;
        randomizeGeometry();
        updateBounds();
    }

    private void randomizeGeometry() {
        float gap = MathUtils.random(gapMin, gapMax);
        float centerMin = minMargin + gap / 2f;
        float centerMax = WORLD_H - (minMargin + gap / 2f);
        float centerY = MathUtils.random(centerMin, centerMax);
        botY = 0f;
        botH = Math.max(minMargin, centerY - gap / 2f);
        topY = centerY + gap / 2f;
        topH = Math.max(minMargin, WORLD_H - topY);
    }

    public void update(float dt) { x -= speed * dt; updateBounds(); }

    public void draw(SpriteBatch batch) {
        batch.draw(bottomTex, x, botY, width, botH);
        batch.draw(topTex, x, topY, width, topH);
    }

    public boolean isOffscreen() { return x + width < 0; }

    public void reset(float newX) {
        x = newX;
        scored = false;
        randomizeGeometry();
        updateBounds();
    }

    public boolean tryScore(float birdX) {
        if (!scored && birdX > x + width) { scored = true; return true; }
        return false;
    }

    public boolean collides(Rectangle birdBounds) {
        return birdBounds.overlaps(topBounds) || birdBounds.overlaps(botBounds);
    }

    private void updateBounds() {
        botBounds.set(x, botY, width, botH);
        topBounds.set(x, topY, width, topH);
    }
}
