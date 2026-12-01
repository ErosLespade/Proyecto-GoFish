package gofish.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class Observable implements IObservable {
    private final List<IObservador> observadores = new ArrayList<>();

    @Override
    public void agregarObservador(IObservador observador) {
        observadores.add(observador);
    }

    @Override
    public void removerObservador(IObservador observador) {
        observadores.remove(observador);
    }

    protected void notificarObservadores(Object evento) {
        for (IObservador o : new ArrayList<>(observadores)) {
            o.actualizar(this, evento);
        }
    }
}
