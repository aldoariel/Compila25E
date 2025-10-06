package edu.fpune.compiladores.sintactico;

import java.util.List;
import edu.fpune.compiladores.lexico.Token;

public class Parser {
    private List<Token> tokens;
    private int posicion = 0;
    private Token tokenActual;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.tokenActual = tokens.get(posicion);
    }

    public NodoAST parse() {
        NodoAST raiz = new NodoAST("Programa"); // nodo raíz para todo el programa

        // Analiza todas las sentencias hasta consumir todos los tokens
		while (posicion < tokens.size()) {
			raiz.agregarHijo(sentencia());
        }

        System.out.println("Análisis sintáctico completado exitosamente.");
        return raiz;
    }

    /** Regla: sentencia -> asignacion | if | while | return */
    private NodoAST sentencia() {
        switch (tokenActual.getTipo()) {
            case "IDENTIFICADOR":
                return asignacion();
            case "PALABRA_CLAVE":
                if (tokenActual.getValor().equals("if")) {
                    return ifSentencia();
                } else if (tokenActual.getValor().equals("while")) {
                    return whileSentencia();
                } else if (tokenActual.getValor().equals("return")) {
                    return returnSentencia();
                }
                break;
        }
        error("Sentencia no reconocida: " + tokenActual.getValor());
        return null; // no debería llegar aquí
    }

    /** Regla: asignacion -> IDENTIFICADOR '=' expresion ';' */
    private NodoAST asignacion() {
        NodoAST nodo = new NodoAST("Asignacion");
        nodo.agregarHijo(new NodoAST("Identificador: " + tokenActual.getValor()));
        avanzar(); // identificador

        consumir("OPERADOR", "=");

        NodoAST expresion = expresion();
        nodo.agregarHijo(expresion);

        consumir("DELIMITADOR", ";");
        return nodo;
    }

    /** Regla: if -> "if" "(" expresion ")" bloque ["else" bloque] */
    private NodoAST ifSentencia() {
        consumir("PALABRA_CLAVE", "if");

        consumir("DELIMITADOR", "(");
        NodoAST condicion = expresion();
        consumir("DELIMITADOR", ")");

        NodoAST bloqueIf = bloque();

        NodoAST nodoIf = new NodoAST("If");
        nodoIf.agregarHijo(new NodoAST("Condición"));
        nodoIf.agregarHijo(condicion);
        nodoIf.agregarHijo(new NodoAST("BloqueIf"));
        nodoIf.agregarHijo(bloqueIf);

        if (tokenActual != null && tokenActual.getValor().equals("else")) {
            consumir("PALABRA_CLAVE", "else");
            NodoAST bloqueElse = bloque();
            nodoIf.agregarHijo(new NodoAST("BloqueElse"));
            nodoIf.agregarHijo(bloqueElse);
        }
        return nodoIf;
    }

    /** Regla: while -> "while" "(" expresion ")" bloque */
    private NodoAST whileSentencia() {
        consumir("PALABRA_CLAVE", "while");

        consumir("DELIMITADOR", "(");
        NodoAST condicion = expresion();
        consumir("DELIMITADOR", ")");

        NodoAST bloqueWhile = bloque();

        NodoAST nodo = new NodoAST("While");
        nodo.agregarHijo(new NodoAST("Condición"));
        nodo.agregarHijo(condicion);
        nodo.agregarHijo(new NodoAST("Bloque"));
        nodo.agregarHijo(bloqueWhile);
        return nodo;
    }

    /** Regla: return -> "return" expresion ';' */
    private NodoAST returnSentencia() {
        consumir("PALABRA_CLAVE", "return");
        NodoAST valor = expresion();
        consumir("DELIMITADOR", ";");

        NodoAST nodo = new NodoAST("Return");
        nodo.agregarHijo(valor);
        return nodo;
    }

    /** Bloque -> '{' sentencia* '}' */
    private NodoAST bloque() {
        consumir("DELIMITADOR", "{");
        NodoAST nodoBloque = new NodoAST("Bloque");

        while (tokenActual != null && !tokenActual.getValor().equals("}")) {
            nodoBloque.agregarHijo(sentencia());
        }

        consumir("DELIMITADOR", "}");
        return nodoBloque;
    }

    // -------------------------------
    // NUEVA JERARQUÍA DE EXPRESIONES
    // -------------------------------

    /** expresion -> comparacion */
    private NodoAST expresion() {
        return comparacion();
    }

    /** comparacion -> suma ( (">" | "<" | "==" | "!=") suma )* */
    private NodoAST comparacion() {
        NodoAST nodo = suma();
        while (tokenActual != null && tokenActual.getTipo().equals("OPERADOR") &&
              (tokenActual.getValor().equals(">") || tokenActual.getValor().equals("<") ||
               tokenActual.getValor().equals("==") || tokenActual.getValor().equals("!="))) {
            String op = tokenActual.getValor();
            avanzar();
            NodoAST derecho = suma();
            NodoAST nuevoNodo = new NodoAST("Op: " + op);
            nuevoNodo.agregarHijo(nodo);
            nuevoNodo.agregarHijo(derecho);
            nodo = nuevoNodo;
        }
        return nodo;
    }

    /** suma -> termino (("+" | "-") termino)* */
    private NodoAST suma() {
        NodoAST nodo = termino();
        while (tokenActual != null && tokenActual.getTipo().equals("OPERADOR") &&
              (tokenActual.getValor().equals("+") || tokenActual.getValor().equals("-"))) {
            String op = tokenActual.getValor();
            avanzar();
            NodoAST derecho = termino();
            NodoAST nuevoNodo = new NodoAST("Op: " + op);
            nuevoNodo.agregarHijo(nodo);
            nuevoNodo.agregarHijo(derecho);
            nodo = nuevoNodo;
        }
        return nodo;
    }

    /** termino -> factor (("*" | "/") factor)* */
    private NodoAST termino() {
        NodoAST nodo = factor();
        while (tokenActual != null && tokenActual.getTipo().equals("OPERADOR") &&
              (tokenActual.getValor().equals("*") || tokenActual.getValor().equals("/"))) {
            String op = tokenActual.getValor();
            avanzar();
            NodoAST derecho = factor();
            NodoAST nuevoNodo = new NodoAST("Op: " + op);
            nuevoNodo.agregarHijo(nodo);
            nuevoNodo.agregarHijo(derecho);
            nodo = nuevoNodo;
        }
        return nodo;
    }

    /** factor -> NUMERO | IDENTIFICADOR | "(" expresion ")" */
    private NodoAST factor() {
        if (tokenActual == null) {
            error("Expresión incompleta (EOF inesperado)");
            return null;
        }

        if (tokenActual.getTipo().equals("NUMERO")) {
            NodoAST nodo = new NodoAST("Numero: " + tokenActual.getValor());
            avanzar();
            return nodo;
        } else if (tokenActual.getTipo().equals("IDENTIFICADOR")) {
            NodoAST nodo = new NodoAST("Identificador: " + tokenActual.getValor());
            avanzar();
            return nodo;
        } else if (tokenActual.getTipo().equals("DELIMITADOR") && tokenActual.getValor().equals("(")) {
            avanzar(); // (
            NodoAST nodo = expresion();
            consumir("DELIMITADOR", ")");
            return nodo;
        }

        error("Factor no reconocido en: " + tokenActual.getValor());
        return null;
    }

    // -------------------------------
    // Helpers
    // -------------------------------
    private void avanzar() {
        posicion++;
        if (posicion < tokens.size()) {
            tokenActual = tokens.get(posicion);
        } else {
            tokenActual = null;
        }
    }

	private void consumir(String tipo, String valorEsperado) {
        if (tokenActual == null || !tokenActual.getTipo().equals(tipo) || !tokenActual.getValor().equals(valorEsperado)) {
            error("Se esperaba '" + valorEsperado + "' y se encontró: " + (tokenActual != null ? tokenActual.getValor() : "EOF"));
        }
        avanzar();
    }

    private void error(String mensaje) {
        throw new RuntimeException("Error sintáctico: " + mensaje + " en posición " + posicion);
    }
}
