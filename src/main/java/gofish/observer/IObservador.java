package gofish.observer;

public interface IObservador {
    void actualizar(IObservable observable, Object evento);
}
