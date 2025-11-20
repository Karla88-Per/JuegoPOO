// main/minijuego/Pregunta.java
package main.minijuego;

public class Pregunta {
    private String texto;
    private String[] opciones;
    private int indiceCorrecto;

    public Pregunta(String t, String[] o, int c){
        texto=t; opciones=o; indiceCorrecto=c;
    }
    public String getTexto(){ return texto; }
    public String[] getOpciones(){ return opciones; }
    public int getIndiceCorrecto(){ return indiceCorrecto; }
}
