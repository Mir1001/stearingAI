package rri.steering;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ai.GdxAI;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.List;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Namizni pregled gdx-ai steering vedenj. Seznam na desni ustreza izboru v
 * {@code SteeringBehaviorsTest} (scene2d del), brez Box2D in Bullet pogona.
 */
public class SteeringDemo extends ApplicationAdapter {
    private static final float SIDEBAR = 300f;

    private Stage stage;
    private Skin skin;
    private ShapeRenderer shapes;
    private List<String> behaviorList;
    private Label helpLabel;
    private final Scene scene = new Scene();
    private final Vector2 pointer = new Vector2();
    private SteeringAgent grabbed;
    private boolean rebuilding;

    @Override
    public void create() {
        shapes = new ShapeRenderer();
        skin = createSkin();
        stage = new Stage(new ScreenViewport());
        buildUi();
        Gdx.input.setInputProcessor(new InputMultiplexer(new PointerInput(), stage));
        layout(Math.max(Gdx.graphics.getWidth(), 960), Math.max(Gdx.graphics.getHeight(), 600));
        show(BehaviorType.values()[behaviorList.getSelectedIndex()]);
    }

    private void buildUi() {
        BitmapFont font = skin.getFont("default-font");
        BitmapFont titleFont = skin.getFont("title-font");

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, new Color(0.12f, 0.14f, 0.16f, 1f));
        Label.LabelStyle helpStyle = new Label.LabelStyle(font, new Color(0.16f, 0.18f, 0.2f, 1f));
        Label.LabelStyle hintStyle = new Label.LabelStyle(font, new Color(0.32f, 0.36f, 0.4f, 1f));

        List.ListStyle listStyle = new List.ListStyle();
        listStyle.font = font;
        listStyle.fontColorSelected = Color.WHITE;
        listStyle.fontColorUnselected = new Color(0.14f, 0.16f, 0.18f, 1f);
        listStyle.selection = skin.newDrawable("white", new Color(0.16f, 0.42f, 0.62f, 1f));
        listStyle.down = listStyle.selection;
        listStyle.over = skin.newDrawable("white", new Color(0.86f, 0.9f, 0.94f, 1f));

        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        scrollStyle.vScroll = skin.newDrawable("white", new Color(0.75f, 0.78f, 0.82f, 1f));
        scrollStyle.vScrollKnob = skin.newDrawable("white", new Color(0.42f, 0.46f, 0.52f, 1f));

        BehaviorType[] types = BehaviorType.values();
        String[] labels = new String[types.length];
        for (int i = 0; i < types.length; i++) labels[i] = types[i].label;

        behaviorList = new List<>(listStyle);
        behaviorList.setItems(labels);
        behaviorList.setSelectedIndex(0);
        behaviorList.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                if (!rebuilding) show(BehaviorType.values()[behaviorList.getSelectedIndex()]);
            }
        });

        ScrollPane scroll = new ScrollPane(behaviorList, scrollStyle);
        scroll.setFadeScrollBars(false);
        scroll.setScrollingDisabled(true, false);

        helpLabel = new Label("", helpStyle);
        helpLabel.setWrap(true);

        Label hint = new Label("Klik na seznam ali tipke ↑ ↓, 1–9 in 0.", hintStyle);
        hint.setWrap(true);

        Label speedLabel = new Label(speedText(scene.timeScale), hintStyle);
        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        sliderStyle.background = skin.newDrawable("slider-bg", Color.WHITE);
        sliderStyle.knob = skin.newDrawable("slider-knob", Color.WHITE);
        Slider speed = new Slider(0.2f, 2f, 0.05f, false, sliderStyle);
        speed.setValue(scene.timeScale);
        speed.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                scene.timeScale = speed.getValue();
                speedLabel.setText(speedText(scene.timeScale));
            }
        });

        Table sidebar = new Table();
        sidebar.top().pad(16f, 16f, 14f, 16f);
        sidebar.add(new Label("Steering", titleStyle)).left().row();
        sidebar.add(new Label("gdx-ai", hintStyle)).left().padBottom(12f).row();
        sidebar.add(scroll).grow().row();
        sidebar.add(speedLabel).left().padTop(12f).row();
        sidebar.add(speed).growX().height(22f).padTop(4f).row();
        sidebar.add(helpLabel).width(SIDEBAR - 36f).padTop(14f).row();
        sidebar.add(hint).width(SIDEBAR - 36f).padTop(8f);

        Table root = new Table();
        root.setFillParent(true);
        root.add().expand().fill();
        root.add(sidebar).width(SIDEBAR).growY();
        stage.addActor(root);
    }

    private void show(BehaviorType type) {
        grabbed = null;
        int width = Math.max(1, Gdx.graphics.getWidth());
        int height = Math.max(1, Gdx.graphics.getHeight());
        scene.reset(width - SIDEBAR, height, type);
        Scenes.populate(scene);
        helpLabel.setText(type.help);
    }

    private void layout(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void resize(int width, int height) {
        layout(width, height);
        if (behaviorList != null) {
            rebuilding = true;
            behaviorList.setSelectedIndex(behaviorList.getSelectedIndex());
            rebuilding = false;
            show(BehaviorType.values()[behaviorList.getSelectedIndex()]);
        }
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stage.act(delta);

        if (scene.width > 1f && scene.height > 1f) {
            float scaled = delta * scene.timeScale;
            GdxAI.getTimepiece().update(scaled);
            trackMouse();
            scene.update(scaled);
        }

        Gdx.gl.glClearColor(1f, 1f, 1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapes.setProjectionMatrix(stage.getCamera().combined);
        shapes.begin(ShapeType.Filled);
        shapes.setColor(Color.WHITE);
        shapes.rect(0f, 0f, scene.width, scene.height);
        shapes.setColor(0.94f, 0.95f, 0.96f, 1f);
        shapes.rect(scene.width, 0f, SIDEBAR, scene.height);
        scene.drawFilled(shapes);
        scene.drawStrokes(shapes);
        shapes.end();

        stage.draw();
    }

    private void trackMouse() {
        if (!scene.trackMouse || scene.mouseTarget == null || grabbed != null) return;
        toWorld(Gdx.input.getX(), Gdx.input.getY(), pointer);
        if (pointer.x < 0f || pointer.y < 0f || pointer.x > scene.width || pointer.y > scene.height) return;
        scene.mouseTarget.position.set(pointer);
        scene.mouseTarget.linearVelocity.setZero();
    }

    private void toWorld(int screenX, int screenY, Vector2 out) {
        out.set(screenX, screenY);
        stage.screenToStageCoordinates(out);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        shapes.dispose();
    }

    private Skin createSkin() {
        Skin skin = new Skin();
        BitmapFont font = new BitmapFont(Gdx.files.internal("ui.fnt"));
        BitmapFont titleFont = new BitmapFont(Gdx.files.internal("ui.fnt"));
        titleFont.getData().setScale(1.35f);
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        titleFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        // Širina 0 pri presledku se raztegne na xadvance in pobere sosednji znak iz atlasa.
        hideSpace(font);
        hideSpace(titleFont);
        skin.add("default-font", font);
        skin.add("title-font", titleFont);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        skin.add("white", new Texture(pixmap));
        pixmap.dispose();

        Pixmap track = new Pixmap(4, 6, Pixmap.Format.RGBA8888);
        track.setColor(0.62f, 0.66f, 0.72f, 1f);
        track.fill();
        skin.add("slider-bg", new Texture(track));
        track.dispose();

        Pixmap knob = new Pixmap(18, 18, Pixmap.Format.RGBA8888);
        knob.setColor(0.1f, 0.4f, 0.78f, 1f);
        knob.fillCircle(9, 9, 8);
        skin.add("slider-knob", new Texture(knob));
        knob.dispose();
        return skin;
    }

    private static void hideSpace(BitmapFont font) {
        BitmapFont.Glyph space = font.getData().getGlyph(' ');
        if (space == null) return;
        space.u = space.u2 = (space.u + space.u2) * 0.5f;
        space.v = space.v2 = (space.v + space.v2) * 0.5f;
        space.width = 0;
        space.height = 0;
    }

    private static String speedText(float scale) {
        return "Hitrost " + Math.round(scale * 100f) + " %";
    }

    private void selectRelative(int delta) {
        int count = BehaviorType.values().length;
        int index = (behaviorList.getSelectedIndex() + delta + count) % count;
        behaviorList.setSelectedIndex(index);
    }

    private class PointerInput extends InputAdapter {
        @Override
        public boolean keyDown(int keycode) {
            if (keycode == Input.Keys.DOWN || keycode == Input.Keys.RIGHT) {
                selectRelative(1);
                return true;
            }
            if (keycode == Input.Keys.UP || keycode == Input.Keys.LEFT) {
                selectRelative(-1);
                return true;
            }
            if (keycode >= Input.Keys.NUM_1 && keycode <= Input.Keys.NUM_9) {
                selectAbsolute(keycode - Input.Keys.NUM_1);
                return true;
            }
            if (keycode >= Input.Keys.NUMPAD_1 && keycode <= Input.Keys.NUMPAD_9) {
                selectAbsolute(keycode - Input.Keys.NUMPAD_1);
                return true;
            }
            if (keycode == Input.Keys.NUM_0 || keycode == Input.Keys.NUMPAD_0) {
                selectAbsolute(9);
                return true;
            }
            return false;
        }

        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            if (button != Input.Buttons.LEFT) return false;
            toWorld(screenX, screenY, SteeringDemo.this.pointer);
            if (SteeringDemo.this.pointer.x >= scene.width) return false;
            grabbed = scene.nearestDraggable(SteeringDemo.this.pointer, scene.trackMouse ? 80f : Float.MAX_VALUE);
            if (grabbed == null) return false;
            moveGrabbed();
            return true;
        }

        @Override
        public boolean touchDragged(int screenX, int screenY, int pointer) {
            if (grabbed == null) return false;
            toWorld(screenX, screenY, SteeringDemo.this.pointer);
            moveGrabbed();
            return true;
        }

        @Override
        public boolean touchUp(int screenX, int screenY, int pointer, int button) {
            if (grabbed == null) return false;
            grabbed = null;
            return true;
        }

        private void moveGrabbed() {
            float x = Math.max(grabbed.boundingRadius, Math.min(scene.width - grabbed.boundingRadius, pointer.x));
            float y = Math.max(grabbed.boundingRadius, Math.min(scene.height - grabbed.boundingRadius, pointer.y));
            grabbed.position.set(x, y);
            grabbed.linearVelocity.setZero();
        }
    }

    private void selectAbsolute(int index) {
        if (index >= 0 && index < BehaviorType.values().length) behaviorList.setSelectedIndex(index);
    }
}
