package Tools;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.megamangame.MegamanMainClass;

import java.util.Random;

/**
 * NeonTheme: sistema de diseño visual "neón synthwave oscuro" para todo el juego.
 *
 * Centraliza la paleta, la tipografía, un fondo synthwave generado por código
 * (cielo con degradé, sol con scanlines, grilla en perspectiva y overlay CRT) y
 * los estilos de barras/labels del HUD. Todas las texturas se generan una sola
 * vez y se cachean, así que llamar a estos helpers desde cualquier pantalla es
 * barato.
 *
 * Creado como parte del rediseño visual del juego.
 */
public class NeonTheme {

    // ---------------------------------------------------------------- Paleta
    public static final Color BG      = new Color(0x0b0221ff); // índigo casi negro
    public static final Color PINK    = new Color(0xff2e97ff); // magenta neón
    public static final Color CYAN    = new Color(0x2de2e6ff); // cyan neón
    public static final Color PURPLE  = new Color(0xb14aedff); // violeta neón
    public static final Color SOFT    = new Color(0xf3e9ffff); // blanco lavanda
    public static final Color YELLOW  = new Color(0xffe066ff); // amarillo sol

    // ---------------------------------------------------------------- Cache
    private static Texture backgroundTex;
    private static Texture trackTex;
    private static Texture frameTex;
    private static Texture panelTex;
    private static Texture panelDownTex;
    private static Texture selectionTex;
    private static Texture pinkTex;
    private static Texture cyanTex;
    private static Texture purpleTex;
    private static BitmapFont sharedFont;

    // ------------------------------------------------------------ Tipografía
    /** Fuente compartida (una sola instancia) con filtrado lineal para escalar prolijo. */
    public static BitmapFont font() {
        if (sharedFont == null) {
            sharedFont = new BitmapFont();
            for (TextureRegion region : sharedFont.getRegions()) {
                region.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
        }
        return sharedFont;
    }

    public static Label.LabelStyle titleStyle()  { return new Label.LabelStyle(font(), PINK); }
    public static Label.LabelStyle menuStyle()    { return new Label.LabelStyle(font(), CYAN); }
    public static Label.LabelStyle textStyle()    { return new Label.LabelStyle(font(), SOFT); }
    public static Label.LabelStyle accentStyle()  { return new Label.LabelStyle(font(), PURPLE); }

    // -------------------------------------------------------------- Fondo
    public static Texture background() {
        if (backgroundTex == null) backgroundTex = buildBackground();
        return backgroundTex;
    }

    /**
     * Dibuja el fondo synthwave a pantalla completa usando el batch del stage.
     * Se llama al principio de render(), antes de stage.draw().
     */
    public static void drawBackground(Stage stage) {
        Batch batch = stage.getBatch();
        stage.getViewport().apply();
        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(background(), 0, 0, MegamanMainClass.Virtual_Width, MegamanMainClass.Virtual_Height);
        batch.end();
    }

    private static Texture buildBackground() {
        final int W = MegamanMainClass.Virtual_Width;   // 800
        final int H = MegamanMainClass.Virtual_Height;  // 600
        final int horizon = 372;

        Pixmap p = new Pixmap(W, H, Pixmap.Format.RGBA8888);
        p.setBlending(Pixmap.Blending.SourceOver);

        Color top  = new Color(0x070018ff);
        Color mid  = new Color(0x2a0a45ff);
        Color glow = new Color(0x7d1f6aff);
        Color tmp  = new Color();

        // --- Cielo: degradé en dos tramos hacia el horizonte
        for (int y = 0; y < horizon; y++) {
            float t = y / (float) horizon;
            if (t < 0.6f) {
                tmp.set(top).lerp(mid, t / 0.6f);
            } else {
                tmp.set(mid).lerp(glow, (t - 0.6f) / 0.4f);
            }
            p.setColor(tmp);
            p.drawLine(0, y, W, y);
        }

        // --- Estrellas
        Random rnd = new Random(1337);
        for (int i = 0; i < 150; i++) {
            int sx = rnd.nextInt(W);
            int sy = rnd.nextInt(horizon - 70);
            p.setColor(1f, 1f, 1f, 0.25f + rnd.nextFloat() * 0.6f);
            p.drawPixel(sx, sy);
            if (rnd.nextInt(7) == 0) p.drawPixel(sx + 1, sy);
        }

        // --- Sol synthwave (degradé vertical + scanlines que crecen hacia abajo)
        int cx = W / 2, cy = horizon - 6, r = 120;
        Color sunTop = YELLOW, sunBot = new Color(0xff2e63ff);
        for (int y = cy - r; y <= cy + r; y++) {
            if (y < 0 || y >= H) continue;
            int dyy = y - cy;
            if (dyy > 0) {
                int grow = 2 + (dyy * 7) / r;      // el hueco se agranda hacia abajo
                if (dyy % 13 < grow) continue;      // fila saltada -> banda vacía
            }
            int dx = (int) Math.sqrt((double) (r * r - dyy * dyy));
            float tt = (y - (cy - r)) / (2f * r);
            tmp.set(sunTop).lerp(sunBot, tt);
            p.setColor(tmp);
            p.drawLine(cx - dx, y, cx + dx, y);
        }

        // --- Piso
        p.setColor(0.02f, 0f, 0.06f, 1f);
        p.fillRectangle(0, horizon, W, H - horizon);

        // --- Línea de horizonte con glow cyan
        p.setColor(CYAN.r, CYAN.g, CYAN.b, 0.95f);
        p.drawLine(0, horizon, W, horizon);
        p.drawLine(0, horizon - 1, W, horizon - 1);
        p.setColor(CYAN.r, CYAN.g, CYAN.b, 0.22f);
        p.drawLine(0, horizon + 2, W, horizon + 2);
        p.drawLine(0, horizon - 3, W, horizon - 3);

        // --- Grilla en perspectiva: líneas horizontales cada vez más separadas
        float yy = horizon;
        float spacing = 3f;
        while (yy < H) {
            int gy = (int) yy;
            float depth = (yy - horizon) / (float) (H - horizon); // 0..1
            p.setColor(PINK.r, PINK.g, PINK.b, 0.15f + depth * 0.5f);
            p.drawLine(0, gy, W, gy);
            spacing *= 1.32f;
            yy += spacing;
        }

        // --- Grilla en perspectiva: líneas verticales convergiendo al punto de fuga
        for (int bx = -W; bx <= 2 * W; bx += 46) {
            p.setColor(PINK.r, PINK.g, PINK.b, 0.32f);
            p.drawLine(cx, horizon, bx, H);
        }

        // --- Overlay de scanlines (CRT)
        p.setColor(0f, 0f, 0f, 0.12f);
        for (int y = 0; y < H; y += 3) {
            p.drawLine(0, y, W, y);
        }

        Texture tex = new Texture(p);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        p.dispose();
        return tex;
    }

    // -------------------------------------------------------------- HUD
    /**
     * Fondo (track) plano oscuro translúcido para las barras. Deliberadamente SIN
     * bordes 9-patch: el ProgressBar reserva el padding del 9-patch para desplazar
     * el knob, y eso deja un hueco entre el relleno y el borde. Con un track plano
     * el relleno cubre exactamente todo el ancho a valor máximo.
     */
    public static TextureRegionDrawable barTrack() {
        if (trackTex == null) {
            Pixmap p = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
            p.setColor(0.09f, 0.03f, 0.18f, 0.66f);
            p.fill();
            trackTex = new Texture(p);
            trackTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            p.dispose();
        }
        return new TextureRegionDrawable(new TextureRegion(trackTex));
    }

    /**
     * Marco neón (9-patch, centro transparente) para envolver una barra. Se usa
     * como fondo de un contenedor: el borde cyan queda siempre visible alrededor
     * y la barra se ve a través del centro transparente.
     */
    public static NinePatchDrawable barFrame() {
        if (frameTex == null) {
            Pixmap p = new Pixmap(12, 12, Pixmap.Format.RGBA8888);
            p.setBlending(Pixmap.Blending.None);
            p.setColor(0f, 0f, 0f, 0f);
            p.fill();
            p.setColor(CYAN.r, CYAN.g, CYAN.b, 0.85f);
            p.fillRectangle(0, 0, 12, 2);
            p.fillRectangle(0, 10, 12, 2);
            p.fillRectangle(0, 0, 2, 12);
            p.fillRectangle(10, 0, 2, 12);
            frameTex = new Texture(p);
            p.dispose();
        }
        return new NinePatchDrawable(new NinePatch(frameTex, 3, 3, 3, 3));
    }

    private static Texture solid(Color c) {
        Pixmap p = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        p.setColor(c);
        p.fill();
        Texture t = new Texture(p);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        p.dispose();
        return t;
    }

    /** Relleno de barra magenta (una instancia nueva de Drawable por llamada). */
    public static TextureRegionDrawable pinkFill() {
        if (pinkTex == null) pinkTex = solid(PINK);
        return new TextureRegionDrawable(new TextureRegion(pinkTex));
    }

    /** Relleno de barra cyan. */
    public static TextureRegionDrawable cyanFill() {
        if (cyanTex == null) cyanTex = solid(CYAN);
        return new TextureRegionDrawable(new TextureRegion(cyanTex));
    }

    /** Relleno de barra violeta. */
    public static TextureRegionDrawable purpleFill() {
        if (purpleTex == null) purpleTex = solid(PURPLE);
        return new TextureRegionDrawable(new TextureRegion(purpleTex));
    }

    // ---------------------------------------------------------- Inputs / UI
    private static Texture borderedPanel(Color fill, Color border) {
        Pixmap p = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        p.setBlending(Pixmap.Blending.SourceOver);
        p.setColor(fill);
        p.fill();
        p.setColor(border);
        p.fillRectangle(0, 0, 16, 2);
        p.fillRectangle(0, 14, 16, 2);
        p.fillRectangle(0, 0, 2, 16);
        p.fillRectangle(14, 0, 2, 16);
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    /** Panel oscuro translúcido con borde cyan (fondo de textfields y botones). */
    public static NinePatchDrawable panel() {
        if (panelTex == null) {
            panelTex = borderedPanel(new Color(0.06f, 0.02f, 0.13f, 0.88f),
                new Color(CYAN.r, CYAN.g, CYAN.b, 0.9f));
        }
        return new NinePatchDrawable(new NinePatch(panelTex, 5, 5, 5, 5));
    }

    /** Variante "presionado": relleno un poco más claro y borde magenta. */
    public static NinePatchDrawable panelDown() {
        if (panelDownTex == null) {
            panelDownTex = borderedPanel(new Color(0.16f, 0.05f, 0.24f, 0.95f),
                new Color(PINK.r, PINK.g, PINK.b, 0.95f));
        }
        return new NinePatchDrawable(new NinePatch(panelDownTex, 5, 5, 5, 5));
    }

    /** Drawable de selección de texto (cyan translúcido). */
    public static TextureRegionDrawable selection() {
        if (selectionTex == null) {
            Pixmap p = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
            p.setColor(CYAN.r, CYAN.g, CYAN.b, 0.35f);
            p.fill();
            selectionTex = new Texture(p);
            p.dispose();
        }
        return new TextureRegionDrawable(new TextureRegion(selectionTex));
    }

    /** Estilo neón para campos de texto. */
    public static TextField.TextFieldStyle textFieldStyle() {
        TextField.TextFieldStyle s = new TextField.TextFieldStyle();
        s.font = font();
        s.fontColor = SOFT;
        s.background = panel();
        s.cursor = cyanFill();      // cursor cyan
        s.selection = selection();
        return s;
    }

    /** Estilo neón para botones con texto. */
    public static TextButton.TextButtonStyle textButtonStyle() {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = font();
        s.fontColor = CYAN;
        s.downFontColor = PINK;
        s.overFontColor = SOFT;
        s.up = panel();
        s.down = panelDown();
        s.over = panelDown();
        return s;
    }
}
