package gofish.modelo;

public class Carta implements Comparable<Carta> {
    private final Palo palo;
    private final int valor;

    public Carta(Palo palo, int valor) {
        this.palo = palo;
        this.valor = valor;
    }

    public Palo getPalo() {
        return palo;
    }

    public int getValor() {
        return valor;
    }

    public static String nombreValor(int valor) {
        switch (valor) {
            case 1:
                return "A";
            case 11:
                return "J";
            case 12:
                return "Q";
            case 13:
                return "K";
            default:
                return String.valueOf(valor);
        }
    }

    @Override
    public int compareTo(Carta otra) {
        if (valor != otra.valor) {
            return Integer.compare(valor, otra.valor);
        }
        return palo.compareTo(otra.palo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Carta)) {
            return false;
        }
        Carta otra = (Carta) o;
        return valor == otra.valor && palo == otra.palo;
    }

    @Override
    public int hashCode() {
        return 31 * valor + palo.hashCode();
    }

    @Override
    public String toString() {
        return nombreValor(valor) + palo.getSimbolo();
    }
}
