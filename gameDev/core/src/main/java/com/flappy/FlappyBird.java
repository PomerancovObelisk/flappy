package com.flappy;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.badlogic.gdx.audio.Music;

public class FlappyBird extends ApplicationAdapter {

    public static final float V_WIDTH = 480f;
    public static final float V_HEIGHT = 800f;

    private OrthographicCamera camera;
    private FitViewport viewport;
    private SpriteBatch batch;

    //bg
    private Texture bgTex;
    private TextureRegion bgRegion;
    private float bgX1 = 0f, bgX2 = 0f;
    private float bgSpeed = 60f;

    private Music bgMusic;
    private float loopStart = 0f;
    private float loopEnd = -1f;

    //cloudyyy
    private Texture cloud1, cloud2, cloud3;
    private final Array<Cloud> clouds = new Array<>();
    private float cloudSpawnTimer = 0f;
    private float cloudSpawnMin = 0.9f;
    private float cloudSpawnMax = 2.0f;


    // Bird txt
    private Texture birdFrame1;
    private Texture birdFrame2;

    private Texture birdFrameDeath;

    // Bird stat
    private TextureRegion currentFrame;
    private float birdW = 92f, birdH = 84f;
    private float birdScale = 1.5f;
    private float birdX, birdY;
    private float velY = 0f;
    private float flapTimer = 0f;
    private boolean isFlapping = false;

    // fyz*ka
    private float GRAVITY = -1800f;
    private float FLAP_VELOCITY = 500f;
    private float MAX_FALL_SPEED = -900f;

    // natoceni
    private float tiltDeg = 0f;

    // DUMB OBSTACLES
    private static class Pipe {
        float x;
        float width;
        float gapY;
        float gapH;
        float speed;
        Color topColor;
        Color bottomColor;
    }


    private final Array<Pipe> pipes = new Array<>();
    private float pipeSpawnTimer = 0f;
    private float pipeSpawnEvery = 2.0f;
    private float pipeSpeed = 130f;
    private float pipeWidth = 80f;
    private float pipeGap = 380f;
    private Texture pixel;
    private boolean gameOver = false;

    @Override
    public void create() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(V_WIDTH, V_HEIGHT, camera);
        viewport.apply();
        camera.position.set(V_WIDTH / 2f, V_HEIGHT / 2f, 0);

        batch = new SpriteBatch();

        bgMusic = Gdx.audio.newMusic(Gdx.files.internal("birdy.mp3"));
        bgMusic.setLooping(true);
        bgMusic.setVolume(0.6f);
        bgMusic.play();

        // bg
        bgTex = new Texture("solid-color-image.png");
        bgTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.ClampToEdge);
        bgRegion = new TextureRegion(bgTex);

        bgX1 = 0f;
        bgX2 = V_WIDTH; // 2. po 1.

        // mraky
        cloud1 = new Texture("cloud1.png");
        cloud2 = new Texture("cloud2.png");
        cloud3 = new Texture("cloud3.png");

        cloud1.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        cloud2.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        cloud3.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        resetCloudSpawn();

//birb
        birdFrame1 = new Texture("pigeon.png");   // up
        birdFrame2 = new Texture("pigeon1.png");  //norma
        birdFrameDeath = new Texture("deadPigeon.png");
        birdFrameDeath.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        birdFrame1.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        birdFrame2.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        currentFrame = new TextureRegion(birdFrame1);

        // pos start
        float drawW = birdW * birdScale;
        float drawH = birdH * birdScale;
        birdX = V_WIDTH * 0.25f - drawW / 2f;
        birdY = V_HEIGHT * 0.5f - drawH / 2f;

        // pipes
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();

        pipes.clear();
        pipeSpawnTimer = 0f;

    }

    @Override
    public void render() {
        float dt = Gdx.graphics.getDeltaTime();

        handleInput();
        applyPhysics(dt);
        updateTilt();

        updateBackground(dt);
        updateClouds(dt);
        updateAnimation(dt);

        if (!gameOver) {
            updatePipes(dt);
            checkCollisions();
        }

        Gdx.gl.glClearColor(0.4f, 0.7f, 1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        float drawW = birdW * birdScale;
        float drawH = birdH * birdScale;

        batch.begin();
        drawBackground();
        drawClouds();
        drawPipes();

        batch.draw(
            currentFrame,
            birdX, birdY,
            drawW / 2f, drawH / 2f,
            drawW, drawH,
            1f, 1f,
            tiltDeg
        );

        if (gameOver) {
            batch.setColor(Color.RED);
        }

        batch.end();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            velY = FLAP_VELOCITY;
            isFlapping = true;
            flapTimer = 0.15f;  // flap kridla
        }
    }

    private void updateAnimation(float dt) {
        if (gameOver) {                         // <- add this guard
            currentFrame = new TextureRegion(birdFrameDeath);
            return;
        }
        if (isFlapping) {
            flapTimer -= dt;
            if (flapTimer <= 0) {
                isFlapping = false;
                currentFrame = new TextureRegion(birdFrame1); // idle
            } else {
                currentFrame = new TextureRegion(birdFrame2); // flap
            }
        } else {
            currentFrame = new TextureRegion(birdFrame1);
        }
    }

    private void applyPhysics(float dt) {
        velY += GRAVITY * dt;
        if (velY < MAX_FALL_SPEED) velY = MAX_FALL_SPEED;  //????

        birdY += velY * dt;

        float drawH = birdH * birdScale;
        if (birdY < 0f) {
            birdY = 0f;
            velY = 0f;
        }
        if (birdY + drawH > V_HEIGHT) {
            birdY = V_HEIGHT - drawH;
            velY = 0f;
        }
    }

    private void updateTilt() {
        tiltDeg = MathUtils.clamp(MathUtils.map(MAX_FALL_SPEED, FLAP_VELOCITY, -50f, 10f, velY), -50f, 10f);
    }

    private void updateBackground(float dt) {
        bgX1 -= bgSpeed * dt;
        bgX2 -= bgSpeed * dt;

        // kolobeh bg
        if (bgX1 + V_WIDTH <= 0) bgX1 = bgX2 + V_WIDTH;
        if (bgX2 + V_WIDTH <= 0) bgX2 = bgX1 + V_WIDTH;
    }

    private void drawBackground() {
        batch.draw(bgRegion, bgX1, 0, V_WIDTH, V_HEIGHT);
        batch.draw(bgRegion, bgX2, 0, V_WIDTH, V_HEIGHT);
    }

    // mracky
    private void updateClouds(float dt) {
        // spawn
        cloudSpawnTimer -= dt;
        if (cloudSpawnTimer <= 0f) {
            spawnCloud();
            resetCloudSpawn();
        }

        // move + cull
        for (int i = clouds.size - 1; i >= 0; i--) {
            Cloud c = clouds.get(i);
            c.x -= c.speed * dt;
            // vert drift
            c.y += c.drift * dt;
            if (c.x + c.drawW < -40f) { //off screenu
                clouds.removeIndex(i);
            }
        }
    }

    private void drawClouds() {
        for (Cloud c : clouds) {
            // apply alpha hehe
            float oldR = batch.getColor().r;
            float oldG = batch.getColor().g;
            float oldB = batch.getColor().b;
            float oldA = batch.getColor().a;

            batch.setColor(oldR, oldG, oldB, c.alpha);
            batch.draw(c.tex, c.x, c.y, c.drawW, c.drawH);

            // reset color
            batch.setColor(oldR, oldG, oldB, oldA);
        }
    }

    private void spawnCloud() {
        // jaky cloud (1/3 each snad)
        Texture tex;
        int pick = MathUtils.random(1, 3);
        if (pick == 1) tex = cloud1;
        else if (pick == 2) tex = cloud2;
        else tex = cloud3;

        // random scale
        float scale = MathUtils.random(0.7f, 1.5f);
        float drawW = tex.getWidth() * scale;
        float drawH = tex.getHeight() * scale;

        Cloud c = new Cloud();
        c.tex   = tex;
        c.x     = V_WIDTH + MathUtils.random(10f, 80f);
        c.y     = MathUtils.random(V_HEIGHT * 0.45f, V_HEIGHT * 0.9f);
        c.speed = MathUtils.random(20f, 45f);
        c.drift = MathUtils.random(-5f, 5f);
        c.alpha = MathUtils.random(0.5f, 0.95f);
        c.drawW = drawW;
        c.drawH = drawH;

        clouds.add(c);
    }


    private static class Cloud {
        Texture tex;
        float x, y;
        float drawW, drawH;
        float speed;
        float alpha;
        float drift;

        Cloud() {}

        Cloud (Texture tex, float x, float y, float drawW, float drawH,
              float speed, float alpha, float drift) {
            this.tex = tex;
            this.x = x;
            this.y = y;
            this.drawW = drawW;
            this.drawH = drawH;
            this.speed = speed;
            this.alpha = alpha;
            this.drift = drift;
        }
    }



    private void resetCloudSpawn() {
        cloudSpawnTimer = MathUtils.random(cloudSpawnMin, cloudSpawnMax);
    }

    private void updatePipes(float dt) {
        pipeSpawnTimer -= dt;
        if (pipeSpawnTimer <= 0f) {
            addPipe(V_WIDTH + 40f);
            pipeSpawnTimer = pipeSpawnEvery;
        }

        for (int i = pipes.size - 1; i >= 0; i--) {
            Pipe p = pipes.get(i);
            p.x -= p.speed * dt;
            if (p.x + p.width < -20f) {
                pipes.removeIndex(i);
            }
        }
    }

    private void drawPipes() {
        // dva rect per pipe
        for (Pipe p : pipes) {
            // top
            batch.setColor(p.topColor);
            batch.draw(pixel, p.x, 0, p.width, p.gapY);
            // bottom
            batch.setColor(p.bottomColor);
            float bottomY = p.gapY + p.gapH;
            batch.draw(pixel, p.x, bottomY, p.width, V_HEIGHT - bottomY);
        }
        // reset color
        batch.setColor(Color.WHITE);
    }

    private void addPipe(float startX) {
        Pipe p = new Pipe();
        p.width = pipeWidth;
        p.gapH = pipeGap;
        p.speed = pipeSpeed;
        p.x = startX;

        // pick a random vertical pos pro gap
        float margin = 40f;
        float minY = margin;
        float maxY = V_HEIGHT - margin - p.gapH;
        p.gapY = MathUtils.random(minY, Math.max(minY, maxY));

        // random barvicka
        p.topColor = new Color(MathUtils.random(), MathUtils.random(), MathUtils.random(), 1f);
        p.bottomColor = new Color(MathUtils.random(), MathUtils.random(), MathUtils.random(), 1f);

        pipes.add(p);
    }

    private void checkCollisions() {
        float drawW = birdW * birdScale;
        float drawH = birdH * birdScale;
        Rectangle birdRect = new Rectangle(birdX, birdY, drawW, drawH);

        for (Pipe p : pipes) {
            Rectangle top = new Rectangle(p.x, 0, p.width, p.gapY);
            float bottomY = p.gapY + p.gapH;
            Rectangle bottom = new Rectangle(p.x, bottomY, p.width, V_HEIGHT - bottomY);

            if (top.overlaps(birdRect) || bottom.overlaps(birdRect)) {
                gameOver = true;
                velY = 0f;
                break;
            }
        }
    }


    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        birdFrame1.dispose();
        birdFrame2.dispose();
        birdFrameDeath.dispose();

        bgTex.dispose();
        cloud1.dispose();
        cloud2.dispose();
        cloud3.dispose();

        if (pixel != null) pixel.dispose();
        if (bgMusic != null) bgMusic.dispose();
    }
}
