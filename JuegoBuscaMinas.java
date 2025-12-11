import java.io.*;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.Scanner;

class Casilla {
    private boolean tieneMina;
    private boolean descubierta;
    private boolean marcada;
    private int minasAlrededor;

    public Casilla() {
        tieneMina = false;
        descubierta = false;
        marcada = false;
        minasAlrededor = 0;
    }

    public boolean tieneMina() { return tieneMina; }
    public void colocarMina() { tieneMina = true; }

    public boolean estaDescubierta() { return descubierta; }
    public void descubrir() { descubierta = true; }

    public boolean estaMarcada() { return marcada; }
    public void marcar() { if (!descubierta) marcada = !marcada; }

    public int getMinasAlrededor() { return minasAlrededor; }
    public void incrementarMinas() { minasAlrededor++; }

    public String mostrar() {
        if (marcada) return "F";
        if (!descubierta) return "#";
        if (tieneMina) return "X";
        return (minasAlrededor == 0) ? " " : String.valueOf(minasAlrededor);
    }
}

class Tablero {
    private int filas, columnas, minas;
    private Casilla[][] casillas;

    public Tablero(int filas, int columnas, int minas) {
        this.filas = filas;
        this.columnas = columnas;
        this.minas = minas;
        casillas = new Casilla[filas][columnas];

        inicializar();
        colocarMinas();
        contarMinas();
    }

    private void inicializar() {
        for (int i = 0; i < filas; i++)
            for (int j = 0; j < columnas; j++)
                casillas[i][j] = new Casilla();
    }

    private void colocarMinas() {
        Random r = new Random();
        int colocadas = 0;

        while (colocadas < minas) {
            int f = r.nextInt(filas);
            int c = r.nextInt(columnas);
            if (!casillas[f][c].tieneMina()) {
                casillas[f][c].colocarMina();
                colocadas++;
            }
        }
    }

    private boolean valido(int f, int c) {
        return f >= 0 && f < filas && c >= 0 && c < columnas;
    }

    private int[][] dirs = {
        {-1,-1},{-1,0},{-1,1},
        { 0,-1},       {0,1},
        { 1,-1},{ 1,0},{1,1}
    };

    private void contarMinas() {
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (!casillas[i][j].tieneMina()) {
                    for (int[] d : dirs) {
                        int ni = i + d[0];
                        int nj = j + d[1];
                        if (valido(ni, nj) && casillas[ni][nj].tieneMina()) {
                            casillas[i][j].incrementarMinas();
                        }
                    }
                }
            }
        }
    }

    public boolean descubrir(int f, int c) {
        if (!valido(f, c)
                || casillas[f][c].estaDescubierta()
                || casillas[f][c].estaMarcada()) {
            return true;
        }

        casillas[f][c].descubrir();

        if (casillas[f][c].tieneMina())
            return false;

        if (casillas[f][c].getMinasAlrededor() == 0) {
            for (int[] d : dirs) {
                int ni = f + d[0], nj = c + d[1];
                descubrir(ni, nj);
            }
        }
        return true;
    }

    public void marcar(int f, int c) {
        if (valido(f, c))
            casillas[f][c].marcar();
    }

    public boolean ganado() {
        for (int i = 0; i < filas; i++)
            for (int j = 0; j < columnas; j++)
                if (!casillas[i][j].tieneMina() && !casillas[i][j].estaDescubierta())
                    return false;
        return true;
    }

    public void mostrar() {
        System.out.print("   ");
        for (int j = 0; j < columnas; j++) System.out.print(j + " ");
        System.out.println();

        for (int i = 0; i < filas; i++) {
            System.out.print((char) ('A' + i) + "  ");
            for (int j = 0; j < columnas; j++) {
                System.out.print(casillas[i][j].mostrar() + " ");
            }
            System.out.println();
        }
    }

    public void revelarMinas() {
        for (int i = 0; i < filas; i++)
            for (int j = 0; j < columnas; j++)
                if (casillas[i][j].tieneMina()) casillas[i][j].descubrir();
    }
}

class Historial {
    private static final String RUTA = "historial.txt";

    public static void guardar(String resultado) {
        try (FileWriter fw = new FileWriter(RUTA, true)) {
            fw.write(LocalDateTime.now() + " - " + resultado + "\n");
        } catch (IOException e) {
            System.out.println("Error al guardar historial.");
        }
    }

    public static void mostrar() {
        System.out.println("\n=== HISTORIAL DE PARTIDAS ===\n");
        try (BufferedReader br = new BufferedReader(new FileReader(RUTA))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                System.out.println(linea);
            }
        } catch (IOException e) {
            System.out.println("No hay historial disponible.");
        }
    }
}

public class JuegoBuscaMinas {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== BUSCAMINAS =====");
            System.out.println("1. Nivel 1 (clásico)");
            System.out.println("2. Nivel 2 (explotan 2 minas para perder)");
            System.out.println("3. Ver historial");
            System.out.println("4. Salir");
            System.out.print("> ");
            int opcion = sc.nextInt();

            if (opcion == 1) jugarNivel1(sc);
            else if (opcion == 2) jugarNivel2(sc);
            else if (opcion == 3) Historial.mostrar();
            else break;
        }

        sc.close();
    }


    private static void jugarNivel1(Scanner sc) {

        Tablero t = new Tablero(10, 10, 10);

        while (true) {
            t.mostrar();
            System.out.println("Acción (descubrir/marcar) + coordenada (ej: descubrir A5):");

            String accion = sc.next();
            String coord = sc.next();

            int fila = coord.toUpperCase().charAt(0) - 'A';
            int col = Integer.parseInt(coord.substring(1));

            if (accion.equalsIgnoreCase("marcar")) {
                t.marcar(fila, col);
            } else if (accion.equalsIgnoreCase("descubrir")) {

                boolean sigue = t.descubrir(fila, col);

                if (!sigue) {
                    t.revelarMinas();
                    t.mostrar();
                    System.out.println("¡¡BOOM!! Has perdido.");
                    Historial.guardar("Nivel 1: PERDIÓ");
                    break;
                }

                if (t.ganado()) {
                    t.mostrar();
                    System.out.println("¡Felicidades, ganaste!");
                    Historial.guardar("Nivel 1: GANÓ");
                    break;
                }
            }
        }
    }

  
    private static void jugarNivel2(Scanner sc) {

        Tablero t = new Tablero(10, 10, 10);
        int minasExplotadas = 0;

        while (true) {
            t.mostrar();
            System.out.println("Acción (descubrir/marcar) + coordenada (ej: descubrir A5):");

            String accion = sc.next();
            String coord = sc.next();

            int fila = coord.toUpperCase().charAt(0) - 'A';
            int col = Integer.parseInt(coord.substring(1));

            if (accion.equalsIgnoreCase("marcar")) {
                t.marcar(fila, col);
            } else if (accion.equalsIgnoreCase("descubrir")) {

                boolean sigue = t.descubrir(fila, col);

                if (!sigue) {
                    minasExplotadas++;
                    System.out.println("\n💥 ¡Pisaste una mina! (Total: " + minasExplotadas + "/2)");
                }

                if (minasExplotadas == 2) {
                    t.revelarMinas();
                    t.mostrar();
                    System.out.println("¡¡BOOM!! Has perdido en el Nivel 2.");
                    Historial.guardar("Nivel 2: PERDIÓ (2 minas)");
                    break;
                }

                if (t.ganado()) {
                    t.mostrar();
                    System.out.println("¡Ganaste el Nivel 2!");
                    Historial.guardar("Nivel 2: GANÓ");
                    break;
                }
            }
        }
    }
}
