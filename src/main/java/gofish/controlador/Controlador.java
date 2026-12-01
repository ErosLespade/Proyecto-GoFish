package gofish.controlador;

import gofish.modelo.Evento;
import gofish.modelo.IJuego;
import gofish.modelo.JuegoException;
import gofish.observer.IObservable;
import gofish.observer.IObservador;
import gofish.vista.IVista;

public class Controlador implements IObservador {
    private final IJuego modelo;
    private IVista vista;

    private interface Accion {
        void ejecutar() throws JuegoException;
    }

    public Controlador(IJuego modelo) {
        this.modelo = modelo;
        modelo.agregarObservador(this);
    }

    public void setVista(IVista vista) {
        this.vista = vista;
    }

    @Override
    public void actualizar(IObservable observable, Object evento) {
        if (evento instanceof Evento.EstadoActualizado) {
            refrescar();
        } else if (evento instanceof Evento) {
            vista.mostrarMensaje(((Evento) evento).describir());
        }
    }

    public void refrescar() {
        vista.mostrarEstado(modelo.getEstado());
    }

    public void agregarJugador(String nombre) {
        ejecutar(() -> modelo.unirse(nombre));
    }

    public void iniciarPartida() {
        ejecutar(() -> modelo.iniciar());
    }

    public void pedir(int idObjetivo, int valor) {
        ejecutar(() -> modelo.pedir(idObjetivo, valor));
    }

    public void nuevaPartida() {
        ejecutar(() -> modelo.nuevaPartida());
    }

    private void ejecutar(Accion accion) {
        try {
            accion.ejecutar();
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        }
    }
}
