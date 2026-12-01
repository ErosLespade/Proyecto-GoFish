package gofish.modelo;

public enum Palo {
    CORAZONES("♥"), DIAMANTES("♦"), PICAS("♠"), TREBOLES("♣");

    private final String simbolo;

    Palo(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public boolean esRojo() {
        return this == CORAZONES || this == DIAMANTES;
    }
}
