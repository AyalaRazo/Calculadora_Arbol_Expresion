package Laboratorio.Practica7_2;

import javax.swing.*;
import java.awt.*;
import java.util.*;

public class CalculadoraArbolExpresion extends JFrame {
    private JTextField pantalla;
    private JTextField resultadoPantalla;
    private JPanel panel;
    private JButton[] botonesNumericos;
    private JButton[] botonesOperadores;
    private JButton botonIgual;
    private JButton botonLimpiar;
    private JButton botonParentesisIzq;
    private JButton botonParentesisDer;
    private JButton botonPunto;
    
    public CalculadoraArbolExpresion() {
        super("Calculadora con Árbol");
        inicializarComponentes();
        configurarVentana();
    }
    
    private void inicializarComponentes() {
        pantalla = new JTextField();
        pantalla.setEditable(true);
        pantalla.setFont(new Font("Arial", Font.BOLD, 16));
        pantalla.setHorizontalAlignment(JTextField.RIGHT);
        
        resultadoPantalla = new JTextField();
        resultadoPantalla.setEditable(false);
        resultadoPantalla.setFont(new Font("Arial", Font.BOLD, 18));
        resultadoPantalla.setHorizontalAlignment(JTextField.RIGHT);
        resultadoPantalla.setBackground(Color.LIGHT_GRAY);
        
        panel = new JPanel();
        panel.setLayout(new GridLayout(5, 4, 5, 5));
        
        botonesNumericos = new JButton[10];
        for (int i = 0; i < 10; i++) {
            botonesNumericos[i] = new JButton(String.valueOf(i));
            botonesNumericos[i].setFont(new Font("Arial", Font.BOLD, 16));
            final int numero = i;
            botonesNumericos[i].addActionListener(e -> {
                pantalla.setText(pantalla.getText() + numero);
            });
        }
        
        botonesOperadores = new JButton[5];
        String[] operadores = {"+", "-", "*", "/", "!"};
        for (int i = 0; i < 5; i++) {
            botonesOperadores[i] = new JButton(operadores[i]);
            botonesOperadores[i].setFont(new Font("Arial", Font.BOLD, 16));
            final String operador = operadores[i];
            botonesOperadores[i].addActionListener(e -> {
                pantalla.setText(pantalla.getText() + " " + operador + " ");
            });
        }
        
        botonPunto = new JButton(".");
        botonPunto.setFont(new Font("Arial", Font.BOLD, 16));
        botonPunto.addActionListener(e -> {
            pantalla.setText(pantalla.getText() + ".");
        });
        
        botonIgual = new JButton("=");
        botonIgual.setFont(new Font("Arial", Font.BOLD, 16));
        botonIgual.addActionListener(e -> {
            try {
                String expresion = pantalla.getText();
                String expresionFormateada = formatearExpresion(expresion);
                System.out.println("Expresión formateada: " + expresionFormateada);
                NodoArbol raiz = construirArbolExpresion(expresionFormateada);
                String expresionPostorden = recorridoPostorden(raiz);
                System.out.println("Expresión postorden: " + expresionPostorden);
                double resultado = evaluarExpresionPostorden(expresionPostorden);
                resultadoPantalla.setText(String.valueOf(resultado));
            } catch (Exception ex) {
                resultadoPantalla.setText("Syntax Error");
                System.out.println("Error: " + ex.getMessage());
            }
        });
        
        botonLimpiar = new JButton("C");
        botonLimpiar.setFont(new Font("Arial", Font.BOLD, 16));
        botonLimpiar.addActionListener(e -> {
            pantalla.setText("");
            resultadoPantalla.setText("");
        });
        
        botonParentesisIzq = new JButton("(");
        botonParentesisIzq.setFont(new Font("Arial", Font.BOLD, 16));
        botonParentesisIzq.addActionListener(e -> {
            pantalla.setText(pantalla.getText() + " ( ");
        });
        
        botonParentesisDer = new JButton(")");
        botonParentesisDer.setFont(new Font("Arial", Font.BOLD, 16));
        botonParentesisDer.addActionListener(e -> {
            pantalla.setText(pantalla.getText() + " ) ");
        });
    }
    
    private void configurarVentana() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 400);
        setLayout(new BorderLayout(5, 5));
        
        JPanel panelSuperior = new JPanel(new GridLayout(2, 1, 5, 5));
        panelSuperior.add(pantalla);
        panelSuperior.add(resultadoPantalla);
        add(panelSuperior, BorderLayout.NORTH);
        
        panel.add(botonLimpiar);
        panel.add(botonParentesisIzq);
        panel.add(botonParentesisDer);
        panel.add(botonesOperadores[4]); // !
        
        panel.add(botonesNumericos[7]);
        panel.add(botonesNumericos[8]);
        panel.add(botonesNumericos[9]);
        panel.add(botonesOperadores[3]); // /
        
        panel.add(botonesNumericos[4]);
        panel.add(botonesNumericos[5]);
        panel.add(botonesNumericos[6]);
        panel.add(botonesOperadores[2]); // *
        
        panel.add(botonesNumericos[1]);
        panel.add(botonesNumericos[2]);
        panel.add(botonesNumericos[3]);
        panel.add(botonesOperadores[1]); // -
        
        panel.add(botonPunto);
        panel.add(botonesNumericos[0]);
        panel.add(botonIgual);
        panel.add(botonesOperadores[0]); // +
        
        add(panel, BorderLayout.CENTER);
        setVisible(true);
    }
    
    private String formatearExpresion(String expresion) {
        // Limpiar la expresión de espacios extras
        expresion = expresion.trim().replaceAll("\\s+", " ");
        
        // Si ya está completamente entre paréntesis, verificar si es válida
        if (expresion.startsWith("(") && expresion.endsWith(")") && balanceadoParentesis(expresion)) {
            return expresion;
        }
        
        // Si no tiene paréntesis o no está correctamente formateada, convertir a tokens
        ArrayList<String> tokens = tokenizarExpresion(expresion);
        
        // Verificar si la expresión es válida
        if (!esExpresionValida(tokens)) {
            throw new IllegalArgumentException("Expresión inválida");
        }
        
        // Aplicar precedencia de operadores
        return aplicarPrecedenciaOperadores(tokens);
    }
    
    private ArrayList<String> tokenizarExpresion(String expresion) {
        ArrayList<String> tokens = new ArrayList<>();
        StringBuilder numeroActual = new StringBuilder();
        
        for (int i = 0; i < expresion.length(); i++) {
            char c = expresion.charAt(i);
            
            if (Character.isDigit(c) || c == '.') {
                numeroActual.append(c);
            } else if (c == ' ') {
                if (numeroActual.length() > 0) {
                    tokens.add(numeroActual.toString());
                    numeroActual = new StringBuilder();
                }
            } else if (esCaracterOperador(c) || c == '(' || c == ')') {
                if (numeroActual.length() > 0) {
                    tokens.add(numeroActual.toString());
                    numeroActual = new StringBuilder();
                }
                tokens.add(String.valueOf(c));
            }
        }
        
        if (numeroActual.length() > 0) {
            tokens.add(numeroActual.toString());
        }
        
        return tokens;
    }
    
    private boolean esCaracterOperador(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '!';
    }
    
    private boolean esExpresionValida(ArrayList<String> tokens) {
        // Verificar que no haya operadores consecutivos
        boolean operadorAnterior = false;
        
        for (String token : tokens) {
            if (esOperador(token)) {
                if (operadorAnterior && !token.equals("!")) {
                    return false; // Dos operadores consecutivos (excepto factorial)
                }
                operadorAnterior = true;
            } else if (token.equals("(") || token.equals(")")) {
                // Permitir paréntesis
                operadorAnterior = false;
            } else {
                // Es un número
                operadorAnterior = false;
            }
        }
        
        // Verificar el balance de paréntesis
        int contador = 0;
        for (String token : tokens) {
            if (token.equals("(")) contador++;
            else if (token.equals(")")) contador--;
            if (contador < 0) return false;
        }
        
        return contador == 0;
    }
    
    private String aplicarPrecedenciaOperadores(ArrayList<String> tokens) {
    // Si no hay tokens, devolver expresión vacía
    if (tokens.isEmpty()) {
        return "";
    }
    
    // Verificar si ya está envuelto en paréntesis externos
    if (tokens.get(0).equals("(")) {
        int contador = 1;
        boolean envuelto = true;
        
        for (int i = 1; i < tokens.size(); i++) {
            if (tokens.get(i).equals("(")) contador++;
            else if (tokens.get(i).equals(")")) contador--;
            
            if (contador == 0 && i < tokens.size() - 1) {
                envuelto = false;
                break;
            }
        }
        
        if (envuelto && contador == 0) {
            // Ya está envuelto correctamente, no necesita más paréntesis externos
            return String.join(" ", tokens);
        }
    }
    
    // Convertir a notación postfija (RPN) y luego reconstruir con paréntesis
    Stack<String> operadores = new Stack<>();
    ArrayList<String> salida = new ArrayList<>();
    
    for (String token : tokens) {
        if (token.matches("-?\\d+(\\.\\d+)?")) {
            salida.add(token);
        } else if (token.equals("(")) {
            operadores.push(token);
        } else if (token.equals(")")) {
            while (!operadores.isEmpty() && !operadores.peek().equals("(")) {
                salida.add(operadores.pop());
            }
            operadores.pop(); // Eliminar el "("
        } else if (esOperador(token)) {
            while (!operadores.isEmpty() && 
                   precedencia(operadores.peek()) >= precedencia(token) && 
                   !operadores.peek().equals("(")) {
                salida.add(operadores.pop());
            }
            operadores.push(token);
        }
    }
    
    while (!operadores.isEmpty()) {
        salida.add(operadores.pop());
    }
    
    // Reconstruir la expresión con paréntesis desde la notación postfija
    Stack<ArrayList<String>> stack = new Stack<>();
    
    for (String token : salida) {
        if (esOperador(token)) {
            if (stack.size() < (token.equals("!") ? 1 : 2)) {
                throw new IllegalArgumentException("Expresión inválida");
            }
           
            ArrayList<String> expr = new ArrayList<>();
            if (token.equals("!")) {
                ArrayList<String> operando = stack.pop();
                expr.add("(");
                expr.addAll(operando);
                expr.add(token);
                expr.add(")");
            } else {
                ArrayList<String> derecho = stack.pop();
                ArrayList<String> izquierdo = stack.pop();
                expr.add("(");
                expr.addAll(izquierdo);
                expr.add(token);
                expr.addAll(derecho);
                expr.add(")");
            }
            stack.push(expr);
        } else {
            ArrayList<String> num = new ArrayList<>();
            num.add(token);
            stack.push(num);
        }
    }
    
    if (stack.size() != 1) {
        throw new IllegalArgumentException("Expresión inválida");
    }
    
    return String.join(" ", stack.pop());
}
    
    private boolean balanceadoParentesis(String expresion) {
        int contador = 0;
        for (char c : expresion.toCharArray()) {
            if (c == '(') contador++;
            else if (c == ')') contador--;
            if (contador < 0) return false;
        }
        return contador == 0;
    }
    
    private NodoArbol construirArbolExpresion(String expresion) {
        ArrayList<String> tokens = tokenizarExpresion(expresion);
        
        Stack<NodoArbol> pilaOperadores = new Stack<>();
        Stack<NodoArbol> pilaOperandos = new Stack<>();
        
        for (String token : tokens) {
            if (token.equals("(")) {
                pilaOperadores.push(new NodoArbol("("));
            } else if (token.equals(")")) {
                while (!pilaOperadores.isEmpty() && !pilaOperadores.peek().dato.equals("(")) {
                    procesarOperador(pilaOperadores, pilaOperandos);
                }
                
                if (!pilaOperadores.isEmpty() && pilaOperadores.peek().dato.equals("(")) {
                    pilaOperadores.pop(); // Descartar el paréntesis izquierdo
                }
            } else if (esOperador(token)) {
                while (!pilaOperadores.isEmpty() && 
                       !pilaOperadores.peek().dato.equals("(") && 
                       precedencia(pilaOperadores.peek().dato) >= precedencia(token)) {
                    procesarOperador(pilaOperadores, pilaOperandos);
                }
                
                pilaOperadores.push(new NodoArbol(token));
            } else {
                // Es un operando
                pilaOperandos.push(new NodoArbol(token));
            }
        }
        
        // Procesar los operadores restantes
        while (!pilaOperadores.isEmpty()) {
            procesarOperador(pilaOperadores, pilaOperandos);
        }
        
        // El resultado debe estar en la cima de la pila de operandos
        if (pilaOperandos.isEmpty()) {
            return null;
        }
        
        return pilaOperandos.pop();
    }
    
    private void procesarOperador(Stack<NodoArbol> pilaOperadores, Stack<NodoArbol> pilaOperandos) {
        NodoArbol operador = pilaOperadores.pop();
        
        if (operador.dato.equals("!")) {
            // Operador unario (factorial)
            if (pilaOperandos.isEmpty()) {
                throw new IllegalArgumentException("Expresión inválida: falta operando para factorial");
            }
            
            NodoArbol operando = pilaOperandos.pop();
            operador.izquierdo = operando;
            pilaOperandos.push(operador);
        } else {
            // Operador binario
            if (pilaOperandos.size() < 2) {
                throw new IllegalArgumentException("Expresión inválida: faltan operandos");
            }
            
            NodoArbol operandoDerecho = pilaOperandos.pop();
            NodoArbol operandoIzquierdo = pilaOperandos.pop();
            
            operador.derecho = operandoDerecho;
            operador.izquierdo = operandoIzquierdo;
            
            pilaOperandos.push(operador);
        }
    }
    
    private int precedencia(String operador) {
        if (operador.equals("!")) return 3;
        if (operador.equals("*") || operador.equals("/")) return 2;
        if (operador.equals("+") || operador.equals("-")) return 1;
        return 0;
    }
    
    private boolean esOperador(String token) {
        return token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/") || token.equals("!");
    }
    
    private String recorridoPostorden(NodoArbol nodo) {
        if (nodo == null) return "";
        
        StringBuilder resultado = new StringBuilder();
        
        if (nodo.izquierdo != null) {
            resultado.append(recorridoPostorden(nodo.izquierdo)).append(" ");
        }
        
        if (nodo.derecho != null) {
            resultado.append(recorridoPostorden(nodo.derecho)).append(" ");
        }
        
        resultado.append(nodo.dato);
        
        return resultado.toString();
    }
    
    private double evaluarExpresionPostorden(String expresionPostorden) {
        String[] tokens = expresionPostorden.trim().split("\\s+");
        Stack<Double> pilaEvaluacion = new Stack<>();
        
        for (String token : tokens) {
            if (esOperador(token)) {
                if (token.equals("!")) {
                    if (pilaEvaluacion.isEmpty()) {
                        throw new IllegalArgumentException("Expresión inválida: falta operando para factorial");
                    }
                    double operando = pilaEvaluacion.pop();
                    pilaEvaluacion.push(factorial(operando));
                } else {
                    if (pilaEvaluacion.size() < 2) {
                        throw new IllegalArgumentException("Expresión inválida: faltan operandos");
                    }
                    double operando2 = pilaEvaluacion.pop();
                    double operando1 = pilaEvaluacion.pop();
                    
                    switch (token) {
                        case "+":
                            pilaEvaluacion.push(operando1 + operando2);
                            break;
                        case "-":
                            pilaEvaluacion.push(operando1 - operando2);
                            break;
                        case "*":
                            pilaEvaluacion.push(operando1 * operando2);
                            break;
                        case "/":
                            if (operando2 == 0) {
                                throw new ArithmeticException("División por cero");
                            }
                            pilaEvaluacion.push(operando1 / operando2);
                            break;
                    }
                }
            } else {
                try {
                    pilaEvaluacion.push(Double.parseDouble(token));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Token inválido: " + token);
                }
            }
        }
        
        if (pilaEvaluacion.size() != 1) {
            throw new IllegalArgumentException("Expresión inválida: sobran operandos");
        }
        
        return pilaEvaluacion.pop();
    }
    
    private double factorial(double n) {
        if (n < 0) {
            throw new IllegalArgumentException("Factorial de número negativo");
        }
        
        // Verificar si es un número entero
        if (n != Math.floor(n)) {
            throw new IllegalArgumentException("Factorial sólo está definido para enteros");
        }
        
        if (n == 0 || n == 1) {
            return 1;
        }
        
        double resultado = 1;
        for (int i = 2; i <= n; i++) {
            resultado *= i;
        }
        return resultado;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CalculadoraArbolExpresion();
        });
    }
    
    private class NodoArbol {
        String dato;
        NodoArbol izquierdo;
        NodoArbol derecho;
        
        public NodoArbol() {
            this.dato = null;
            this.izquierdo = null;
            this.derecho = null;
        }
        
        public NodoArbol(String dato) {
            this.dato = dato;
            this.izquierdo = null;
            this.derecho = null;
        }
    }
}