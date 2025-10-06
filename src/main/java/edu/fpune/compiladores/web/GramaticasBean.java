package edu.fpune.compiladores.web;

import java.util.List;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import edu.fpune.compiladores.gramaticas.AnalizadorGramaticas;

@ManagedBean(name = "gramaticasBean") // nombre igual al del xhtml
@ViewScoped
public class GramaticasBean {
    private String gramatica;
    private String tipo;
    private List<String> derivaciones;

    public void analizar() {
        AnalizadorGramaticas ag = new AnalizadorGramaticas();
        tipo = ag.detectarTipo(gramatica);
        derivaciones = ag.generarDerivaciones("S", gramatica);
    }


    public String getGramatica() { return gramatica; }
    public void setGramatica(String gramatica) { this.gramatica = gramatica; }
    public String getTipo() { return tipo; }
    public List<String> getDerivaciones() { return derivaciones; }
}
