package io.github.PrimerJuego;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms.
 */
public class Main extends ApplicationAdapter implements InputProcessor {
    private SpriteBatch batch;
    private Texture image;
    //Objeto que recoge el mapa de baldosas
    private TiledMap mapa;

    //Capa del mapa donde se encuentran los tesoros
    private TiledMapTileLayer capaTesoros;

    //Ancho y alto del mapa en tiles
    private int anchoTiles, altoTiles;

    //Celda en la que el mapa finaliza
    //private Vector2 celdaFinal;

    //Arrays bidimensionales de booleanos que contienen los obstáculos y los tesoros del mapa
    private boolean[][] obstaculo, tesoro;

    //Objeto con el que se pinta el mapa de baldosas
    private TiledMapRenderer mapaRenderer;

    //Variables de ancho y alto
    int anchoMapa, altoMapa, anchoCelda, altoCelda;

    //Variable para contabilizar el número de tesoros
    int totalTesoros;

    // Cámara que nos da la vista del juego
    private OrthographicCamera camara;

    //Variables para las dimensiones de la pantalla
    private float anchuraPantalla, alturaPantalla;

    private Vector2 posicionJugador;

    // Este atributo indica el tiempo en segundos transcurridos desde que se inicia la animación,
// servirá para determinar qué frame se debe representar
    private float stateTime;

    //Booleanos que determinan la dirección de marcha del sprite
    private static boolean izquierda, derecha, arriba, abajo;

    //Dimensiones del sprite
    private int anchoJugador;
    private int altoJugador;

    //Objeto que permite dibujar en el método render() imágenes 2D
    private SpriteBatch sb;

    //Constantes que indican el numero de filas y columnas de la hoja de sprites
    private static final int FRAME_COLS = 4;
    private static final int FRAME_ROWS = 4;
    private static final int FRAME_COLS_ENEMY = 10;
    private static final int FRAME_ROWS_ENEMY = 4;

    // Atributo en el que se cargará la imagen del personaje principal.
    private Texture imagenPrincipal;

    //Animacion que se muestra en el metodo render()
    private Animation<TextureRegion> jugador;

    //Animaciones para cada una de las direcciones de mvto. del jugador
    private Animation<TextureRegion> jugadorArriba;
    private Animation<TextureRegion> jugadorDerecha;
    private Animation<TextureRegion> jugadorAbajo;
    private Animation<TextureRegion> jugadorIzquierda;

    //Velocidad de desplazamiento del jugador para cada iteración del bucle de renderizado
    private float velocidadJugador;

    //Celdas inicial y final del recorrido del personaje principal
    private Vector2 celdaInicial, celdaFinal;

    private int cuentaTesoros;

    //variable que controla el avance de tiempo para los npc
    private float stateTimeNPC;

    //Jugadores no principales
    private Texture[] imgNPC;

    //Array de animaciones activas de los npc
    private Animation[] npc;

    //Array de animaciones de los NPC para cada dirección
    private Animation[] npcArriba;
    private Animation[] npcDerecha;
    private Animation[] npcAbajo;
    private Animation[] npcIzquierda;

    //Numero de NPC que hay en el juego
    private static final int numeroNPC = 6;
    //Posiciones de los NPC
    private Vector2[] posicionNPC;
    //Posiciones iniciales
    private Vector2[] origen;
    //Posiciones finales
    private Vector2[] destino;
    //Velocidad de desplazamiento de los NPC
    private float velocidadNPC;

    //Elementos para la musica
    private Music musicaJuego;

    //Elementos para los sonidos
    private Sound tesoroEncontrado;
    private Sound pillado;
    private Sound fracaso;
    private Sound exito;

    private Sound pasos;
    private int cycle, cycle_ant;

    //Elementos para sobreimpresionar informacion
    private BitmapFont fontVidas;
    private BitmapFont fontTesoros;

    //Numero de vidas del jugador
    private int nVidas=3;
    private int contadorVidas=0;

    //win y gameover
    private boolean gameOver = false;
    private boolean gameWon  = false;
    private BitmapFont fontGameOver;
    private BitmapFont fontWin;

    private Vector2 respawn;

    TiledMapTileLayer capaCheckpoints;

    Texture rainTex;
    float rainOffset;

    private Texture heartTex;
    private static final int MAX_VIDAS = 3;
    final float SCALE = 0.1f;

    private Texture treasureTex;



    @Override
    public void create() {
        System.out.println("inicio");
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
        //Cargamos el mapa de baldosas desde la carpeta de assets
        mapa = new TmxMapLoader().load("Map/map.tmx");
        mapaRenderer = new OrthogonalTiledMapRenderer(mapa);


//Determinamos el alto y ancho del mapa de baldosas. Para ello necesitamos extraer la capa
//base del mapa y, a partir de ella, determinamos el número de celdas a lo ancho y alto,
//así como el tamaño de la celda, que multiplicando por el número de celdas a lo alto y
//ancho, da como resultado el alto y ancho en pixeles del mapa.
        TiledMapTileLayer capa = (TiledMapTileLayer) mapa.getLayers().get(0);

//Determinamos el ancho y alto de cada celda
        anchoCelda = (int) capa.getTileWidth();
        altoCelda = (int) capa.getTileHeight();

//Determinamos el ancho y alto del mapa completo
        anchoMapa = capa.getWidth() * anchoCelda;
        altoMapa = capa.getHeight() * altoCelda;

//Cargamos las capas de los obstáculos y las de los pasos en el TiledMap.
        TiledMapTileLayer capaSuelo = (TiledMapTileLayer) mapa.getLayers().get(0);
        TiledMapTileLayer capaObstaculos2 = (TiledMapTileLayer) mapa.getLayers().get(1);
        TiledMapTileLayer capaObstaculos = (TiledMapTileLayer) mapa.getLayers().get(2);
        TiledMapTileLayer capaPasos = (TiledMapTileLayer) mapa.getLayers().get(3);
        capaCheckpoints = (TiledMapTileLayer) mapa.getLayers().get("Checkpoints");
        TiledMapTileLayer capaProfundidad = (TiledMapTileLayer) mapa.getLayers().get(4);
        TiledMapTileLayer capaProfundidad2 = (TiledMapTileLayer) mapa.getLayers().get(5);
        capaTesoros = (TiledMapTileLayer) mapa.getLayers().get(6);


//El numero de tiles es igual en todas las capas. Lo tomamos de la capa Suelo
        anchoTiles = capaSuelo.getWidth();
        altoTiles = capaSuelo.getHeight();

//Creamos un array bidimensional de booleanos para obstáculos y tesoros
        obstaculo = new boolean[anchoTiles][altoTiles];
        tesoro = new boolean[anchoTiles][altoTiles];

//Rellenamos los valores recorriendo el mapa
        for (int x = 0; x < anchoTiles; x++) {
            for (int y = 0; y < altoTiles; y++) {
                //rellenamos el array bidimensional de los obstaculos
                obstaculo[x][y] = (((capaObstaculos.getCell(x, y) != null) || capaObstaculos2.getCell(x, y) != null) //obstaculos de la capa Obstaculos
                    && (capaPasos.getCell(x, y) == null)); //que no sean pasos permitidos de la capa Pasos
                //rellenamos el array bidimensional de los tesoros
                tesoro[x][y] = (capaTesoros.getCell(x, y) != null);
                //contabilizamos cuántos tesoros se han incluido en el mapa
                if (tesoro[x][y]) totalTesoros++;
            }
        }

//Posiciones inicial y final del recorrido
        celdaInicial = new Vector2(15, 2);
        celdaFinal = new Vector2(27, 4);
        respawn = new Vector2(celdaInicial);

        //Inicializamos la cámara del juego
        anchuraPantalla = Gdx.graphics.getWidth();
        alturaPantalla = Gdx.graphics.getHeight();

//Creamos una cámara que mostrará una zona del mapa (igual en todas las plataformas)
        int anchoCamara = 400, altoCamara = 300;
        camara = new OrthographicCamera(anchoCamara, altoCamara);

//Actualizamos la posición de la cámara
        camara.update();

        posicionJugador = new Vector2(posicionaMapa(celdaInicial));

        //Ponemos a cero el atributo stateTime, que marca el tiempo de ejecución de la animación del personaje principal
        stateTime = 0f;

//Cargamos la imagen del personaje principal en el objeto img de la clase Texture
        imagenPrincipal = new Texture(Gdx.files.internal("Map/Walk_Personaje.png"));

//Sacamos los frames de img en un array bidimensional de TextureRegion
        TextureRegion[][] tmp = TextureRegion.split(imagenPrincipal, imagenPrincipal.getWidth() / FRAME_COLS, imagenPrincipal.getHeight() / FRAME_ROWS);

//Creamos el objeto SpriteBatch que nos permitirá crear animaciones dentro del método render()
        sb = new SpriteBatch();

//Creamos las distintas animaciones en bucle, teniendo en cuenta que el timepo entre frames será 150 milisegundos

        float frameJugador = 0.15f;

        jugadorAbajo = new Animation<>(frameJugador, tmp[0]); //Fila 0, dirección abajo
        jugadorAbajo.setPlayMode(Animation.PlayMode.LOOP);
        jugadorIzquierda = new Animation<>(frameJugador, tmp[3]); //Fila 1, dirección izquierda
        jugadorIzquierda.setPlayMode(Animation.PlayMode.LOOP);
        jugadorDerecha = new Animation<>(frameJugador, tmp[2]); //Fila 2, dirección derecha
        jugadorDerecha.setPlayMode(Animation.PlayMode.LOOP);
        jugadorArriba = new Animation<>(frameJugador, tmp[1]); //Fila 3, dirección arriba
        jugadorArriba.setPlayMode(Animation.PlayMode.LOOP);

//En principio se utiliza la animación en la dirección abajo
        jugador = jugadorAbajo;

//Dimensiones del jugador
        anchoJugador = tmp[0][0].getRegionWidth();
        altoJugador = tmp[0][0].getRegionHeight();
//Variable para contar los tesoros recogidos
        cuentaTesoros = 0;

//Velocidad del jugador (puede hacerse un menú de configuración para cambiar la dificultad del juego)
        velocidadJugador = 0.75f;

        //Ponemos a cero el atributo stateTimeNPC, que marca el tiempo de ejecución de los npc
        stateTimeNPC = 0f;

//Velocidad de los NPC
        velocidadNPC = 0.25f; //Vale cualquier múltiplo de 0.25f
//Creamos arrays de animaciones para los NPC
//Las animaciones activas
        npc = new Animation[numeroNPC];

//Las animaciones direccionales
        npcAbajo = new Animation[numeroNPC];
        npcIzquierda = new Animation[numeroNPC];
        npcDerecha = new Animation[numeroNPC];
        npcArriba = new Animation[numeroNPC];

//Posiciones actuales, origen y destino de los npc
        posicionNPC = new Vector2[numeroNPC];
        origen = new Vector2[numeroNPC];
        destino = new Vector2[numeroNPC];

//Creamos los arrays (filas) de imágenes para cada npc extrayéndolos
//de las imágenes png de los distintos sprites

//Array de imágenes para cada npc
        imgNPC = new Texture[numeroNPC];

//Imágenes de cada npc
        imgNPC[0] = new Texture(Gdx.files.internal("Map/Walk.png"));
        imgNPC[1] = new Texture(Gdx.files.internal("Map/Walk.png"));
        imgNPC[2] = new Texture(Gdx.files.internal("Map/Walk.png"));
        imgNPC[3] = new Texture(Gdx.files.internal("Map/Walk.png"));
        imgNPC[4] = new Texture(Gdx.files.internal("Map/Walk.png"));
        imgNPC[5] = new Texture(Gdx.files.internal("Map/Walk.png"));

//Extraemos los frames de cada imagen en tmp[][]
        for (int i = 0; i < numeroNPC; i++) {
            //Sacamos los frames de img en un array de TextureRegion
            tmp = TextureRegion.split(imgNPC[i], imgNPC[i].getWidth() / FRAME_COLS_ENEMY, imgNPC[i].getHeight() / FRAME_ROWS_ENEMY);

            //Creamos las distintas animaciones, teniendo en cuenta el tiempo entre frames
            float frameNPC = 0.15f;

            npcAbajo[i] = new Animation<>(frameNPC, tmp[0]);
            npcAbajo[i].setPlayMode(Animation.PlayMode.LOOP);
            npcIzquierda[i] = new Animation<>(frameNPC, tmp[3]);
            npcIzquierda[i].setPlayMode(Animation.PlayMode.LOOP);
            npcDerecha[i] = new Animation<>(frameNPC, tmp[2]);
            npcDerecha[i].setPlayMode(Animation.PlayMode.LOOP);
            npcArriba[i] = new Animation<>(frameNPC, tmp[1]);
            npcArriba[i].setPlayMode(Animation.PlayMode.LOOP);

            //Las animaciones activas iniciales de todos los npc las seteamos en dirección abajo
            npc[i] = npcAbajo[i];
        }

//RECORRIDO DE LOS NPC. Indicamos las baldosas de inicio y fin de su recorrido y  usamos
//la funcion posicionaMapa para traducirlo a puntos del mapa.
        origen[0] = posicionaMapa(new Vector2(19, 3));
        destino[0] = posicionaMapa(new Vector2(22, 3));
        origen[1] = posicionaMapa(new Vector2(13, 5));
        destino[1] = posicionaMapa(new Vector2(17, 5));
        origen[2] = posicionaMapa(new Vector2(5, 7));
        destino[2] = posicionaMapa(new Vector2(8, 7));
        origen[3] = posicionaMapa(new Vector2(4, 15));
        destino[3] = posicionaMapa(new Vector2(7, 15));
        origen[4] = posicionaMapa(new Vector2(26, 12));
        destino[4] = posicionaMapa(new Vector2(26, 16));
        origen[5] = posicionaMapa(new Vector2(16, 8));
        destino[5] = posicionaMapa(new Vector2(16, 12));
//POSICION INICIAL DE LOS NPC
        for (int i = 0; i < numeroNPC; i++) {
            posicionNPC[i] = new Vector2();
            posicionNPC[i].set(origen[i]);
        }

        //Inicializamos la musica de fondo del juego (Cambiar)
        musicaJuego = Gdx.audio.newMusic(Gdx.files.internal("Music/music.wav"));
        musicaJuego.setLooping(true);

        //Inicializamos los sonidos (Cambiar)
        tesoroEncontrado = Gdx.audio.newSound(Gdx.files.internal("Music/Coin.wav"));
        pillado = Gdx.audio.newSound(Gdx.files.internal("Music/Zombie.wav"));
        fracaso = Gdx.audio.newSound(Gdx.files.internal("Music/Gore.wav"));
        exito = Gdx.audio.newSound(Gdx.files.internal("Music/exit.wav"));

        //Sonido de pasos (Cambiar)
        pasos = Gdx.audio.newSound(Gdx.files.internal("Music/paso_060.mp3"));
        cycle = 0;
        cycle_ant = 0;//Sirven para controlar los ciclos de reproduccion del sonido pasos

        //Textos sobreimpresionados (Cambiar)
        fontVidas = new BitmapFont(Gdx.files.internal("Fonts/default.fnt"));
        fontTesoros = new BitmapFont(Gdx.files.internal("Fonts/default.fnt"));




        // texto gameover
        fontGameOver = new BitmapFont(Gdx.files.internal("Fonts/default.fnt"));
        fontGameOver.getData().setScale(3f);
        fontGameOver.setColor(Color.RED);

        // FONT VICTORY
        fontWin = new BitmapFont(Gdx.files.internal("Fonts/default.fnt"));
        fontWin.getData().setScale(2f);
        fontWin.setColor(Color.GREEN);

        //cargar lluvia
        rainTex = new Texture(Gdx.files.internal("rain.png"));
        rainOffset = 0;
        //cargar corazon
        heartTex = new Texture(Gdx.files.internal("heart.png"));
        //cargar tesoro
        treasureTex = new Texture(Gdx.files.internal("tesoro.png"));

        // ——————————————————————————————
        // Carga de fuente bitmap "monster"
        // ——————————————————————————————

        // 1) Font principal para HUD (visitantes, tesoros…)
        fontTesoros = new BitmapFont(
            Gdx.files.internal("Fonts/monster.fnt"),
            Gdx.files.internal("Fonts/monster.png"),  // si tu .fnt NO incluye la ruta al png
            false
        );
        fontTesoros.setColor(Color.WHITE);
        fontTesoros.getData().setScale(1f); // 1× por defecto; ajusta si la ves pequeña/grande

        // 2) Font para GAME OVER
        fontGameOver = new BitmapFont(
            Gdx.files.internal("Fonts/monster.fnt"),
            Gdx.files.internal("Fonts/monster.png"),
            false
        );
        fontGameOver.setColor(Color.RED);
        fontGameOver.getData().setScale(3f);  // igual al scale que tenías

        // 3) Font para VICTORIA
        fontWin = new BitmapFont(
            Gdx.files.internal("Fonts/monster.fnt"),
            Gdx.files.internal("Fonts/monster.png"),
            false
        );
        fontWin.setColor(Color.GREEN);
        fontWin.getData().setScale(1f);

        // (Opcional) si usas fontVidas, la puedes cargar igual:
        fontVidas = new BitmapFont(
            Gdx.files.internal("Fonts/monster.fnt"),
            Gdx.files.internal("Fonts/monster.png"),
            false
        );
        fontVidas.setColor(Color.WHITE);
        fontVidas.getData().setScale(1f);


    }

    @Override
    public void render() {

        float dt = Gdx.graphics.getDeltaTime();
        float speed = 400;                     // píxeles por segundo
        rainOffset = (rainOffset + speed * dt) % rainTex.getHeight();


        if (rainOffset > rainTex.getHeight()) rainOffset %= rainTex.getHeight();
        //ponemos a la escucha de eventos la propia clase del juego
        Gdx.input.setInputProcessor(this);

        if (gameWon) {
            // Limpia pantalla y configura la proyección
            ScreenUtils.clear(0, 0, 0, 1);
            batch.setProjectionMatrix(new Matrix4().setToOrtho2D(
                0, 0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
            ));

            batch.begin();

            float screenWidth  = Gdx.graphics.getWidth();
            float screenHeight = Gdx.graphics.getHeight();
            float lineSpacing  = 20f;  // espacio extra entre líneas

            // Textos a mostrar
            String title       = "¡LO HAS CONSEGUIDO!";
            String vidasText   = "Has muerto " + contadorVidas + (contadorVidas == 1 ? " vez" : " veces");
            String tesorosText = "Has conseguido " + cuentaTesoros + " de 11 tesoros";

            // Mide cada línea
            GlyphLayout layoutTitle   = new GlyphLayout(fontWin, title);
            GlyphLayout layoutVidas   = new GlyphLayout(fontWin, vidasText);
            GlyphLayout layoutTesoros = new GlyphLayout(fontWin, tesorosText);

            // Calcula altura total del bloque de texto
            float totalHeight = layoutTitle.height + layoutVidas.height + layoutTesoros.height
                + lineSpacing * 2;

            // Punto de partida vertical (centrado)
            float y = screenHeight / 2f + totalHeight / 2f;

            // Dibuja título
            float xTitle = (screenWidth - layoutTitle.width) / 2f;
            fontWin.draw(batch, layoutTitle, xTitle, y);

            // Baja y dibuja vidas
            y -= layoutTitle.height + lineSpacing;
            float xVidas = (screenWidth - layoutVidas.width) / 2f;
            fontWin.draw(batch, layoutVidas, xVidas, y);

            // Baja y dibuja tesoros
            y -= layoutVidas.height + lineSpacing;
            float xTesoros = (screenWidth - layoutTesoros.width) / 2f;
            fontWin.draw(batch, layoutTesoros, xTesoros, y);

            batch.end();

            if (musicaJuego.isPlaying()) {
                musicaJuego.stop();
                exito.play();
            }
            return;
        }

        if (gameOver) {
            // Limpia pantalla y configura la proyección
            ScreenUtils.clear(0, 0, 0, 1);
            batch.setProjectionMatrix(new Matrix4().setToOrtho2D(
                0, 0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
            ));

            batch.begin();

            // Dibuja "GAME OVER" centrado
            GlyphLayout layout = new GlyphLayout(fontGameOver, "GAME OVER");
            float x = (Gdx.graphics.getWidth()  - layout.width)  / 2f;
            float y = (Gdx.graphics.getHeight() + layout.height) / 2f;
            fontGameOver.draw(batch, layout, x, y);

            batch.end();

            if (musicaJuego.isPlaying()) {
                musicaJuego.stop();
                fracaso.play();
            }
            return;
        }
        //Centramos la camara en el jugador principal
        camara.position.set(posicionJugador, 0);

//Comprobamos que la cámara no se salga de los límites del mapa de baldosas con el método MathUtils.clamp
        camara.position.x = MathUtils.clamp(camara.position.x,
            camara.viewportWidth / 2f,
            anchoMapa - camara.viewportWidth / 2f);
        camara.position.y = MathUtils.clamp(camara.position.y,
            camara.viewportHeight / 2f,
            altoMapa - camara.viewportHeight / 2f);

//Actualizamos la cámara del juego
        camara.update();
//Vinculamos el objeto que dibuja el mapa con la cámara del juego
        mapaRenderer.setView(camara);
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        batch.begin();
        batch.draw(image, 140, 210);
        batch.end();

        //Para borrar la pantalla
        Gdx.gl.glClearColor(0.0f, 0.0f, 0.0f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

//Dibujamos las capas del mapa
//Posteriormente quitaremos la capa de profundidad para intercalar a los personajes
        int[] capas = {0, 1, 2, 3, 5, 6, 7};
        mapaRenderer.render(capas);

        //ANIMACION DEL JUGADOR

//En este método actualizaremos la posición del jugador principal
        actualizaPosicionJugador();

// Indicamos al SpriteBatch que se muestre en el sistema de coordenadas específicas de la cámara.
        sb.setProjectionMatrix(camara.combined);

        // dibujar lluvia:
        batch.begin();
        int cols = Gdx.graphics.getWidth()  / rainTex.getWidth()  +2;
        int rows = Gdx.graphics.getHeight() / rainTex.getHeight() +2;
        for (int i = 0; i < cols; i++) {
            for (int j = -1; j < rows; j++) {
                float x = i * rainTex.getWidth();
                // de abajo hacia arriba sería:
//      float y = j * rainTex.getHeight() + rainOffset - rainTex.getHeight();
                // de arriba hacia abajo:
                float y = j * rainTex.getHeight() - rainOffset;
                batch.draw(rainTex, x, y);
            }
        }
        batch.end();
//Inicializamos el objeto SpriteBatch
        sb.begin();

//cuadroActual contendrá el frame que se va a mostrar en cada momento.
        TextureRegion cuadroActual = jugador.getKeyFrame(stateTime);
        sb.draw(cuadroActual, posicionJugador.x, posicionJugador.y);

        //Deteccion de colisiones con NPC
        detectaColisiones();

        //Dibujamos las animaciones de los NPC
        for (int i = 0; i < numeroNPC; i++) {
            actualizaPosicionNPC(i);
            cuadroActual = (TextureRegion) npc[i].getKeyFrame(stateTimeNPC);
            sb.draw(cuadroActual, posicionNPC[i].x, posicionNPC[i].y);
        }

        //Pintamos la capa de profundidad del mapa de baldosas.
        capas = new int[2];
        capas[0] = 4; //Número de la capa de profundidad
        capas[1] = 5; //Número de la capa de profundidad
        mapaRenderer.render(capas);



//        //Capa HuB
        String infoTesoros = "Tesoros: " + cuentaTesoros;
//        String infoVidas = "Vidas: " + nVidas;

        // 2. Dibuja los corazones en la esquina superior izquierda de la cámara
        float heartWidth  = heartTex.getWidth()  * SCALE;
        float heartHeight = heartTex.getHeight() * SCALE;

        float startX = camara.position.x - camara.viewportWidth/2f + 10;
        float startY = camara.position.y + camara.viewportHeight/2f - heartHeight - 10;
        float spacing = 5; // separación entre corazones

        for (int i = 0; i < MAX_VIDAS; i++) {
            if (i < nVidas) {
                sb.draw(
                    heartTex,
                    startX + i * (heartWidth + spacing), // x
                    startY,                               // y
                    heartWidth,                           // ancho
                    heartHeight                           // alto
                );
            }
        }

        // 2) Ahora, en la esquina superior derecha, dibujamos el icono de tesoro y su contador:
        float margin   = 10f;
        float iconSize = 32f;


        // coordenadas de la esquina superior derecha del HUD
        float hudRightX = camara.position.x + camara.viewportWidth/2f - margin;
        float hudTopY   = camara.position.y + camara.viewportHeight/2f - margin;

        // a) icono
        float iconX = hudRightX - iconSize;
        float iconY = hudTopY   - iconSize;
        sb.draw(treasureTex,            // sustituye por tu Texture de icono
            iconX, iconY,
            iconSize, iconSize);

        // b) contador numérico, a la izquierda del icono
        String count = String.valueOf(cuentaTesoros);
        GlyphLayout layout = new GlyphLayout(fontTesoros, count);
        float textX = iconX - spacing - layout.width;
        float textY = iconY + iconSize/2f + layout.height/2f;
        fontTesoros.draw(sb, count, textX, textY);


//Finalizamos el objeto SpriteBatch
        sb.end();


        stateTimeNPC += Gdx.graphics.getDeltaTime();

//        //Reproducimos la musica del juego
        if (!musicaJuego.isPlaying())
            musicaJuego.play();


    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();

        //TiledMap
        mapa.dispose();

        //Texture
        imagenPrincipal.dispose();

        //Music
        musicaJuego.dispose();

        //Sound
        tesoroEncontrado.dispose();
        pillado.dispose();
        exito.dispose();
        fracaso.dispose();
        fontGameOver.dispose();
        fontWin.dispose();
        heartTex.dispose();

//SpriteBatch
        if (sb.isDrawing())
            sb.dispose();

        imgNPC[0].dispose();
        imgNPC[1].dispose();
        imgNPC[2].dispose();
        imgNPC[3].dispose();
        imgNPC[4].dispose();
        imgNPC[5].dispose();

        pasos.dispose();
        treasureTex.dispose();
    }


    private Vector2 posicionaMapa(Vector2 celda) {
        Vector2 res = new Vector2();
        if (celda.x + 1 > anchoTiles ||
            celda.y + 1 > altoTiles) {  //Si la peticion esta mal, situamos en el origen del mapa
            res.set(0, 0);
        }
        res.x = celda.x * anchoCelda;
        res.y = (altoTiles - 1 - celda.y) * altoCelda;
        return res;
    }

    private void actualizaPosicionJugador() {

        //Guardamos la posicion del jugador por si encontramos algun obstaculo
        Vector2 posicionAnterior = new Vector2();
        posicionAnterior.set(posicionJugador);

        //Los booleanos izquierda, derecha, arriba y abajo recogen la dirección del personaje,
        //para permitir direcciones oblícuas no deben ser excluyentes.
        //Pero sí debemos excluir la simultaneidad entre arriba/abajo e izquierda/derecha
        //para no tener direcciones contradictorias
        if (izquierda) {
            posicionJugador.x -= velocidadJugador;
            jugador = jugadorIzquierda;
        }
        if (derecha) {
            posicionJugador.x += velocidadJugador;
            jugador = jugadorDerecha;
        }
        if (arriba) {
            posicionJugador.y += velocidadJugador;
            jugador = jugadorArriba;
        }
        if (abajo) {
            posicionJugador.y -= velocidadJugador;
            jugador = jugadorAbajo;
        }

        //Avanzamos el stateTime del jugador principal cuando hay algún estado de movimiento activo
        if (izquierda || derecha || arriba || abajo) {
            stateTime += Gdx.graphics.getDeltaTime();
        }

        //Limites en el mapa para el jugador
        posicionJugador.x = MathUtils.clamp(posicionJugador.x, 0, anchoMapa - anchoJugador);
        posicionJugador.y = MathUtils.clamp(posicionJugador.y, 0, altoMapa - altoJugador);

        //Detección de obstaculos
        if (obstaculo(posicionJugador))
            posicionJugador.set(posicionAnterior);

        //Deteccion de fin del mapa
        //Detección de fin del mapa
        if (celdaActual(posicionJugador).epsilonEquals(celdaFinal)) {
            gameWon = true;
        }

//        Vector2 currentCell = celdaActual(posicionJugador);
//        TiledMapTileLayer.Cell checkpointCell =
//            capaCheckpoints.getCell((int)currentCell.x, (int)currentCell.y);
//        if (checkpointCell != null) {
//            // refresca tu punto de respawn
//            respawn.set(currentCell);
//            // y destruye el tile para que no vuelva a activarse
//            checkpointCell.setTile(null);
//            Gdx.app.log("Checkpoint", "activado en " + currentCell);
//        }

        //Deteccion de tesoros: calculamos la celda en la que se encuentran los límites de la zona de contacto.
        int limIzq = (int) ((posicionJugador.x + 0.25 * anchoJugador) / anchoCelda);
        int limDrcha = (int) ((posicionJugador.x + 0.75 * anchoJugador) / anchoCelda);
        int limSup = (int) ((posicionJugador.y + 0.25 * altoJugador) / altoCelda);
        int limInf = (int) ((posicionJugador.y) / altoCelda);

        if (tesoro[limIzq][limInf]) {
            TiledMapTileLayer.Cell celda = capaTesoros.getCell(limIzq, limInf);
            celda.setTile(null);
            tesoro[limIzq][limInf] = false;
            tesoroEncontrado.play();
            cuentaTesoros++;
        } else if (tesoro[limDrcha][limSup]) {
            TiledMapTileLayer.Cell celda = capaTesoros.getCell(limDrcha, limSup);
            celda.setTile(null);
            tesoro[limDrcha][limSup] = false;
            tesoroEncontrado.play();
            cuentaTesoros++;
        }

        //Límite inferior izquierdo
        if (tesoro[limIzq][limInf]) {
            TiledMapTileLayer.Cell celda = capaTesoros.getCell(limIzq, limInf);
            celda.setTile(null);
            tesoro[limIzq][limInf] = false;
            cuentaTesoros++;
        } //Límite superior derecho
        else if (tesoro[limDrcha][limSup]) {
            TiledMapTileLayer.Cell celda = capaTesoros.getCell(limDrcha, limSup);
            celda.setTile(null);
            tesoro[limDrcha][limSup] = false;
            cuentaTesoros++;
        }

        // chequea los cuatro “puntos” como si fuesen tesoros:
        int[][] puntos = {
            {limIzq, limInf},
            {limIzq, limSup},
            {limDrcha, limInf},
            {limDrcha, limSup}
        };

        for (int[] p : puntos) {
            int cx = p[0], cy = p[1];
            TiledMapTileLayer.Cell cp = capaCheckpoints.getCell(cx,cy);
            if (cp != null) {
                // actualiza el respawn a esa celda de tile
                respawn.set(cx,19 - cy);
                // elimina el checkpoint para que ya no lo pise otra vez
                cp.setTile(null);
                Gdx.app.log("Checkpoint", "activado en celda " + cx + "," + (19- cy));
                break; // si quieres sólo el primero
            }
        }

        //Control del sonido de los pasos del jugador
        if (izquierda || derecha || arriba || abajo) {
            stateTime += Gdx.graphics.getDeltaTime();
            cycle = (int) (stateTime / 0.6f);
            if (cycle != cycle_ant)
                pasos.play(0.5f);
            cycle_ant = cycle;
        }

    }

    //Método que permite actualizar la posición de los NPC para cada iteración
//Los npc harán un recorrido de izquierda a derecha y volver, o de arriba a abajo y volver.
    private void actualizaPosicionNPC(int i) {

        if (posicionNPC[i].y < destino[i].y) {
            posicionNPC[i].y += velocidadNPC;
            npc[i] = npcArriba[i];
        }
        if (posicionNPC[i].y > destino[i].y) {
            posicionNPC[i].y -= velocidadNPC;
            npc[i] = npcAbajo[i];
        }
        if (posicionNPC[i].x < destino[i].x) {
            posicionNPC[i].x += velocidadNPC;
            npc[i] = npcDerecha[i];
        }
        if (posicionNPC[i].x > destino[i].x) {
            posicionNPC[i].x -= velocidadNPC;
            npc[i] = npcIzquierda[i];
        }

        posicionNPC[i].x = MathUtils.clamp(posicionNPC[i].x, 0, anchoMapa - anchoJugador);
        posicionNPC[i].y = MathUtils.clamp(posicionNPC[i].y, 0, altoMapa - altoJugador);

        //Dar la vuelta al NPC cuando llega a un extremo
        if (posicionNPC[i].epsilonEquals(destino[i])) {
            destino[i].set(origen[i]);
            origen[i].set(posicionNPC[i]);
        }
    }

    //Metodo que detecta si hay un obstaculo en una determinada posicion
    private boolean obstaculo(Vector2 posicion) {
        int limIzq = (int) ((posicion.x + 0.25 * anchoJugador) / anchoCelda);
        int limDrcha = (int) ((posicion.x + 0.75 * anchoJugador) / anchoCelda);
        int limSup = (int) ((posicion.y + 0.25 * altoJugador) / altoCelda);
        int limInf = (int) ((posicion.y) / altoCelda);

        return obstaculo[limIzq][limInf] || obstaculo[limDrcha][limSup];
    }

    //Método que convierte la posición del jugador en la celda en la que está
    private Vector2 celdaActual(Vector2 posicion) {
        return new Vector2((int) (posicion.x / anchoCelda), (altoTiles - 1 - (int) (posicion.y / altoCelda)));
    }

    //Método que detecta si se producen colisiones usando rectángulos
    private void detectaColisiones() {
        //Vamos a comprobar que el rectángulo de contacto del jugador
        //no se solape con el rectángulo de contacto del npc
        Rectangle rJugador = new Rectangle((float) (posicionJugador.x + 0.25 * anchoJugador), (float) (posicionJugador.y + 0.25 * altoJugador),
            (float) (0.5 * anchoJugador), (float) (0.5 * altoJugador));
        Rectangle rNPC;
        //Ahora recorremos el array de NPC, para cada uno generamos su rectángulo de contacto
        for (int i = 0; i < numeroNPC; i++) {
            rNPC = new Rectangle((float) (posicionNPC[i].x + 0.1 * anchoJugador), (float) (posicionNPC[i].y + 0.1 * altoJugador),
                (float) (0.8 * anchoJugador), (float) (0.8 * altoJugador));
            //Si hay colision
            if (rJugador.overlaps(rNPC)) {
                //pausamos la musica, guardando el instante actual de reproducción
                float posicionMusica = musicaJuego.getPosition();
                musicaJuego.pause();
                //reproducimos el sonido "pillado"
                pillado.play();
                nVidas--;
                contadorVidas++;

                // Si nos quedamos sin vidas, activamos Game Over
                if (nVidas == 0) {
                    gameOver = true;
                }
                // 3) Reinicia posición al tile inicial
                posicionJugador.set(posicionaMapa(respawn));
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                musicaJuego.setPosition(posicionMusica);
                //reanudamos la musica del juego
                musicaJuego.play();
            }//Si no hay colisión no se hace nada

        }
    }


//Con estos setters se impide la situacion de direcciones contradictorias pero no las
//direcciones compuestas que permiten movimientos oblícuos

    private void setIzquierda(boolean izq) {
        if (derecha && izq) derecha = false;
        izquierda = izq;
    }

    private void setDerecha(boolean der) {
        if (izquierda && der) izquierda = false;
        derecha = der;
    }

    private void setArriba(boolean arr) {
        if (abajo && arr) abajo = false;
        arriba = arr;
    }

    private void setAbajo(boolean abj) {
        if (arriba && abj) arriba = false;
        abajo = abj;
    }

    @Override
    public boolean keyDown(int keycode) {
        switch (keycode) {
            case Input.Keys.LEFT:
                setIzquierda(true);
                break;
            case Input.Keys.RIGHT:
                setDerecha(true);
                break;
            case Input.Keys.UP:
                setArriba(true);
                break;
            case Input.Keys.DOWN:
                setAbajo(true);
                break;
        }
        return true;
    }

    @Override
    public boolean keyUp(int keycode) {

        switch (keycode) {
            case Input.Keys.LEFT:
                setIzquierda(false);
                break;
            case Input.Keys.RIGHT:
                setDerecha(false);
                break;
            case Input.Keys.UP:
                setArriba(false);
                break;
            case Input.Keys.DOWN:
                setAbajo(false);
                break;
        }

        //Para ocultar/mostrar las distintas capas pulsamos desde el 1 en adelante...
        int codigoCapa = keycode - Input.Keys.NUM_1;
        if (codigoCapa <= 4)
            mapa.getLayers().get(codigoCapa).setVisible(!mapa.getLayers().get(codigoCapa).isVisible());

        return true;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        Vector3 clickCoordinates = new Vector3(screenX, screenY, 0f);
        //Transformamos las coordenadas del vector a coordenadas de nuestra camara
        Vector3 pulsacion3d = camara.unproject(clickCoordinates);
        Vector2 pulsacion = new Vector2(pulsacion3d.x, pulsacion3d.y);

        //Calculamos la diferencia entre la pulsacion y el centro del jugador
        Vector2 centroJugador = new Vector2(posicionJugador).add((float) anchoJugador / 2, (float) altoJugador / 2);
        Vector2 diferencia = new Vector2(pulsacion.sub(centroJugador));

        //Vamos a determinar la intencion del usuario para mover al personaje en funcion del
        //angulo entre la pulsacion y la posicion del jugador
        float angulo = diferencia.angleDeg();

        if (angulo > 30 && angulo <= 150) setArriba(true);
        if (angulo > 120 && angulo <= 240) setIzquierda(true);
        if (angulo > 210 && angulo <= 330) setAbajo(true);
        if ((angulo > 0 && angulo <= 60) || (angulo > 300 && angulo < 360)) setDerecha(true);

        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {

        setArriba(false);
        setAbajo(false);
        setIzquierda(false);
        setDerecha(false);

        return true;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        //mismo caso que touchDown
        touchDown(screenX, screenY, pointer, 0);
        return true;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }

}
