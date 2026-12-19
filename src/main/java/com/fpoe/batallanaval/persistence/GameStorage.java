package com.fpoe.batallanaval.persistence;

import com.fpoe.batallanaval.facade.GameFacade;
import java.io.*;
import java.nio.file.*;
import static java.nio.file.StandardCopyOption.*;

/** Guarda la ultima batalla local y su resumen legible. */
public final class GameStorage {
    private static final Path DIR = Path.of(System.getProperty("user.home"), ".batalla-naval");
    private static final Path DATA = DIR.resolve("partida.ser");
    private static final Path TEXT = DIR.resolve("jugador.txt");

    private GameStorage() {}

    /** Guarda ambos tableros, turno y resumen.
     * @param game partida iniciada
     * @throws IOException si falla la escritura */
    public static void save(GameFacade game) throws IOException {
        Files.createDirectories(DIR);
        Path tmp = Files.createTempFile(DIR, "game", ".tmp");
        try {
            try (var out = new ObjectOutputStream(Files.newOutputStream(tmp))) {
                out.writeObject(game);
            }
            try {
                Files.move(tmp, DATA, ATOMIC_MOVE, REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, DATA, REPLACE_EXISTING);
            }
            Files.writeString(TEXT, summary(game));
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    /** Recupera la ultima partida sin generar otra flota.
     * @return partida activa o null si no existe o termino
     * @throws IOException si los datos son ilegibles o incompatibles */
    public static GameFacade load() throws IOException {
        if (Files.notExists(DATA)) return null;
        try (var in = new ObjectInputStream(Files.newInputStream(DATA))) {
            in.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                "maxdepth=40;maxrefs=10000;maxbytes=1048576;maxarray=1000;"
                + "com.fpoe.batallanaval.model.*;com.fpoe.batallanaval.facade.GameFacade;"
                + "java.util.ArrayList;java.util.Random;java.lang.Object;java.lang.Enum;"
                + "java.lang.Integer;java.lang.Number;java.lang.String;!*"));
            if (!(in.readObject() instanceof GameFacade game))
                throw new IOException("Archivo de partida invalido");
            syncSummary(game);
            return game.getWinner() == null ? game : null;
        } catch (ClassNotFoundException | RuntimeException ex) {
            throw new IOException("Partida incompatible o danada", ex);
        }
    }

    /** Construye el contenido del archivo plano en el formato original.
     * @param game partida guardada
     * @return nombre y cantidad de barcos enemigos hundidos
     */
    private static String summary(GameFacade game) {
        return "Nickname: " + game.getNickname()
                + "\nBarcos enemigos hundidos: " + game.getSunkCount() + "\n";
    }

    /** Lee y compara el resumen con la partida serializada. Si falta o no
     * coincide, intenta regenerarlo sin impedir que se recupere la partida.
     * @param game partida leida del archivo serializado
     */
    private static void syncSummary(GameFacade game) {
        String expected = summary(game);
        try {
            if (Files.exists(TEXT) && Files.size(TEXT) < 65536
                    && Files.readString(TEXT).equals(expected)) return;
        } catch (IOException ex) {
            System.err.println("No se pudo leer el resumen: " + ex.getMessage());
        }
        try {
            Files.writeString(TEXT, expected);
        } catch (IOException ex) {
            System.err.println("No se pudo actualizar el resumen: " + ex.getMessage());
        }
    }
}
