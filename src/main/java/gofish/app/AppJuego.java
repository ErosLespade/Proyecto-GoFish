package gofish.app;

import gofish.controlador.Controlador;
import gofish.modelo.Partida;
import gofish.vista.VistaConsola;
import javafx.application.Application;
import javafx.stage.Stage;

public class AppJuego extends Application {

    @Override
    public void start(Stage stage) {
        Partida modelo = new Partida();
        Controlador controlador = new Controlador(modelo);
        VistaConsola vista = new VistaConsola(controlador, stage);
        controlador.setVista(vista);
        vista.iniciar();
        controlador.refrescar();
    }
}
