package gofish.modelo;

import gofish.observer.IObservable;

public interface IJuego extends IObservable {
    void unirse(String nombre) throws JuegoException;

    void iniciar() throws JuegoException;

    void pedir(int idObjetivo, int valor) throws JuegoException;

    void nuevaPartida() throws JuegoException;

    EstadoJuego getEstado();
}
