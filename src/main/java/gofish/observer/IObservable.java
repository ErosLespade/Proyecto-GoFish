package gofish.observer;

public interface IObservable {
    void agregarObservador(IObservador observador);

    void removerObservador(IObservador observador);
}
