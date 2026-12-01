package gofish.vista;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import gofish.controlador.Controlador;
import gofish.modelo.Carta;
import gofish.modelo.EstadoJuego;
import gofish.modelo.Fase;
import gofish.modelo.ResumenJugador;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

public class VistaConsola implements IVista {
    private final Controlador controlador;
    private final Stage ventana;
    private final TextArea salida = new TextArea();
    private final TextField entrada = new TextField();
    private final Button btnEnviar = new Button("Enviar");

    private EstadoJuego ultimo;
    private String ultimaClave = "";
    private String ultimaMano = "";

    public VistaConsola(Controlador controlador, Stage ventana) {
        this.controlador = controlador;
        this.ventana = ventana;
        armarVentana();
    }

    private void armarVentana() {
        salida.setEditable(false);
        salida.setWrapText(true);
        salida.setStyle("-fx-font-family: monospace;");
        entrada.setPromptText("Escribí un comando (ayuda)");
        entrada.setStyle("-fx-font-family: monospace;");
        HBox.setHgrow(entrada, Priority.ALWAYS);
        HBox abajo = new HBox(8, entrada, btnEnviar);
        abajo.setPadding(new Insets(8));

        BorderPane raiz = new BorderPane();
        raiz.setCenter(salida);
        raiz.setBottom(abajo);

        Runnable enviar = () -> {
            String linea = entrada.getText();
            entrada.clear();
            procesar(linea);
        };
        entrada.setOnAction(e -> enviar.run());
        btnEnviar.setOnAction(e -> enviar.run());

        ventana.setTitle("Go Fish - consola");
        ventana.setScene(new Scene(raiz, 760, 520));
    }

    @Override
    public void iniciar() {
        ventana.show();
        escribir("Bienvenido a Go Fish. Escribí 'ayuda' para ver los comandos.");
        entrada.requestFocus();
    }

    @Override
    public void mostrarEstado(EstadoJuego estado) {
        ultimo = estado;
        String clave = estado.getFase() + "|" + estado.getIdTurno() + "|" + estado.getJugadores().size();
        boolean cambio = !clave.equals(ultimaClave);
        String mano = textoMano(estado);
        if (cambio) {
            escribir("-- " + encabezado(estado));
        }
        if (estado.getFase() == Fase.EN_JUEGO && (cambio || !mano.equals(ultimaMano))) {
            escribir("Mano de " + nombreDelTurno(estado) + ": " + mano);
        }
        ultimaClave = clave;
        ultimaMano = mano;
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        escribir(mensaje);
    }

    @Override
    public void mostrarError(String error) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, error);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void procesar(String linea) {
        String texto = linea.trim();
        if (texto.isEmpty()) {
            return;
        }
        escribir("> " + texto);
        String[] partes = texto.split("\\s+");
        switch (partes[0].toLowerCase()) {
            case "ayuda":
                ayuda();
                break;
            case "jugador":
                controlador.agregarJugador(String.join(" ", Arrays.copyOfRange(partes, 1, partes.length)));
                break;
            case "iniciar":
                controlador.iniciarPartida();
                break;
            case "pedir":
                pedir(partes);
                break;
            case "mano":
                escribir(ultimo == null || ultimo.getFase() != Fase.EN_JUEGO ? "No hay partida en juego"
                        : "Mano de " + nombreDelTurno(ultimo) + ": " + textoMano(ultimo));
                break;
            case "mesa":
                mostrarMesa();
                break;
            case "ranking":
                mostrarRanking();
                break;
            case "nueva":
                controlador.nuevaPartida();
                break;
            default:
                escribir("Comando desconocido. Escribí 'ayuda'.");
        }
    }

    private void pedir(String[] partes) {
        if (partes.length < 3 || ultimo == null) {
            escribir("Uso: pedir <jugador> <valor>   (ejemplo: pedir Ana 7)");
            return;
        }
        int valor = parsearValor(partes[partes.length - 1]);
        if (valor == 0) {
            escribir("Valor inválido. Usá A, 2 a 10, J, Q o K");
            return;
        }
        String nombre = String.join(" ", Arrays.copyOfRange(partes, 1, partes.length - 1));
        for (ResumenJugador j : ultimo.getJugadores()) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                controlador.pedir(j.getId(), valor);
                return;
            }
        }
        escribir("No hay ningún jugador llamado " + nombre);
    }

    private int parsearValor(String texto) {
        switch (texto.toLowerCase()) {
            case "a":
                return 1;
            case "j":
                return 11;
            case "q":
                return 12;
            case "k":
                return 13;
            default:
                try {
                    int v = Integer.parseInt(texto);
                    return v >= 1 && v <= 13 ? v : 0;
                } catch (NumberFormatException e) {
                    return 0;
                }
        }
    }

    private void ayuda() {
        escribir("Comandos:\n"
                + "  jugador <nombre>     suma un jugador (2 a 6, antes de empezar)\n"
                + "  iniciar              empieza la partida\n"
                + "  pedir <jugador> <v>  el jugador en turno pide un valor (A, 2-10, J, Q, K)\n"
                + "  mano                 muestra la mano del jugador en turno\n"
                + "  mesa                 muestra jugadores, sets y pozo\n"
                + "  ranking              muestra las victorias\n"
                + "  nueva                arma otra partida cuando terminó la anterior");
    }

    private void mostrarMesa() {
        if (ultimo == null || ultimo.getJugadores().isEmpty()) {
            escribir("Todavía no hay jugadores");
            return;
        }
        for (ResumenJugador j : ultimo.getJugadores()) {
            String marca = j.getId() == ultimo.getIdTurno() ? "▶ " : "  ";
            escribir(marca + j.getNombre() + ": " + j.getCantidadCartas() + " cartas, sets: "
                    + (j.getSets().isEmpty() ? "-" : textoSets(j.getSets())));
        }
        escribir("Pozo: " + ultimo.getCartasEnPozo() + " cartas");
    }

    private void mostrarRanking() {
        if (ultimo == null || ultimo.getRanking().isEmpty()) {
            escribir("Todavía no hay victorias registradas");
            return;
        }
        List<Map.Entry<String, Integer>> entradas = new ArrayList<>(ultimo.getRanking().entrySet());
        entradas.sort((a, b) -> b.getValue() - a.getValue());
        for (Map.Entry<String, Integer> e : entradas) {
            escribir("  " + e.getKey() + ": " + e.getValue());
        }
    }

    private String encabezado(EstadoJuego e) {
        switch (e.getFase()) {
            case ESPERANDO:
                return "Jugadores (" + e.getJugadores().size() + "/6): " + nombres(e)
                        + ". Sumá con 'jugador <nombre>' y escribí 'iniciar' (mínimo 2)";
            case EN_JUEGO:
                return "Turno de " + nombreDelTurno(e) + " (pozo: " + e.getCartasEnPozo()
                        + " cartas). Usá: pedir <jugador> <valor>";
            default:
                return "Partida terminada. Escribí 'nueva' para jugar otra";
        }
    }

    private String nombres(EstadoJuego e) {
        List<String> lista = new ArrayList<>();
        for (ResumenJugador j : e.getJugadores()) {
            lista.add(j.getNombre());
        }
        return lista.isEmpty() ? "nadie todavía" : String.join(", ", lista);
    }

    private String nombreDelTurno(EstadoJuego e) {
        for (ResumenJugador j : e.getJugadores()) {
            if (j.getId() == e.getIdTurno()) {
                return j.getNombre();
            }
        }
        return "?";
    }

    private String textoMano(EstadoJuego e) {
        List<String> cartas = new ArrayList<>();
        for (Carta c : e.getManoDelTurno()) {
            cartas.add(c.toString());
        }
        return cartas.isEmpty() ? "(sin cartas)" : String.join("  ", cartas);
    }

    private String textoSets(List<Integer> sets) {
        List<String> nombres = new ArrayList<>();
        for (int valor : sets) {
            nombres.add(Carta.nombreValor(valor));
        }
        return String.join(",", nombres);
    }

    private void escribir(String texto) {
        salida.appendText(texto + "\n");
    }
}
