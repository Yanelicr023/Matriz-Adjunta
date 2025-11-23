import java.io.*;
import java.util.*;

public class Adjunta {

    public static void main(String[] args) {
        try {
            String entrada = "matriz.txt";
            String salidaAdj = "adjunta.txt";
            String salidaDet = "det.txt";

            double[][] matriz = leerMatrizDesdeArchivo(entrada);

            if (matriz.length != matriz[0].length) {
                throw new Exception("La matriz debe ser cuadrada (n x n).");
            }

            System.out.println("Matriz original:");
            imprimirMatriz(matriz);

            double det = determinante(matriz);
            System.out.printf("%nDeterminante: %.4f%n", det);

            double[][] adj = adjunta(matriz);

            System.out.println("\nMatriz adjunta:");
            imprimirMatriz(adj);

            guardarMatrizEnArchivo(adj, salidaAdj);
            guardarDeterminanteEnArchivo(det, salidaDet);

            System.out.println("\nLa matriz adjunta se guardó correctamente en " + salidaAdj);
            System.out.println("El determinante se guardó en " + salidaDet);

        } catch (FileNotFoundException fnf) {
            System.out.println("Error: no se encontró el archivo 'matriz.txt' en la carpeta actual.");
        } catch (IOException ioe) {
            System.out.println("Error de E/S: " + ioe.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // LEER MATRIZ DESDE ARCHIVO
    public static double[][] leerMatrizDesdeArchivo(String nombreArchivo) throws Exception {
        List<double[]> filas = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(nombreArchivo));

        String linea;
        while ((linea = br.readLine()) != null) {
            linea = linea.trim();
            if (linea.isEmpty()) continue; // ignorar líneas vacías

            String[] partes = linea.split("\\s+");
            double[] fila = new double[partes.length];

            for (int i = 0; i < partes.length; i++) {
                fila[i] = Double.parseDouble(partes[i]);
            }

            filas.add(fila);
        }
        br.close();

        if (filas.isEmpty()) {
            throw new Exception("El archivo está vacío o no contiene datos.");
        }

        // Validar que todas las filas tengan la misma longitud
        int cols = filas.get(0).length;
        for (double[] f : filas) {
            if (f.length != cols) {
                throw new Exception("Las filas de la matriz no tienen la misma longitud.");
            }
        }

        double[][] matriz = new double[filas.size()][cols];
        for (int i = 0; i < filas.size(); i++) {
            matriz[i] = filas.get(i);
        }

        return matriz;
    }

    // GUARDAR MATRIZ EN ARCHIVO
    public static void guardarMatrizEnArchivo(double[][] matriz, String nombreArchivo) throws IOException {
        PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo));
        for (double[] fila : matriz) {
            for (int j = 0; j < fila.length; j++) {
                pw.print(fila[j]);
                if (j < fila.length - 1) pw.print(" ");
            }
            pw.println();
        }
        pw.close();
    }

    // GUARDAR DETERMINANTE
    public static void guardarDeterminanteEnArchivo(double det, String nombreArchivo) throws IOException {
        PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo));
        pw.printf("%.10f%n", det);
        pw.close();
    }

    // IMPRIMIR MATRIZ (formato con 4 decimales)
    public static void imprimirMatriz(double[][] matriz) {
        for (double[] fila : matriz) {
            for (double valor : fila) {
                System.out.printf("%10.4f ", valor);
            }
            System.out.println();
        }
    }

    // DETERMINANTE (recursivo por cofactores)
    public static double determinante(double[][] matriz) {
        int n = matriz.length;
        if (n == 1) return matriz[0][0];
        if (n == 2) {
            return matriz[0][0] * matriz[1][1] - matriz[0][1] * matriz[1][0];
        }

        double det = 0.0;
        for (int j = 0; j < n; j++) {
            double[][] sub = submatriz(matriz, 0, j);
            det += Math.pow(-1, j) * matriz[0][j] * determinante(sub);
        }
        return det;
    }

    // SUBMATRIZ: elimina la fila `fila` y la columna `columna`
    public static double[][] submatriz(double[][] matriz, int fila, int columna) {
        int n = matriz.length;
        double[][] sub = new double[n - 1][n - 1];

        int r = 0;
        for (int i = 0; i < n; i++) {
            if (i == fila) continue;
            int c = 0;
            for (int j = 0; j < n; j++) {
                if (j == columna) continue;
                sub[r][c] = matriz[i][j];
                c++;
            }
            r++;
        }

        return sub;
    }

    // MATRIZ DE COFACTORES
    public static double[][] matrizCofactores(double[][] matriz) {
        int n = matriz.length;
        double[][] cofact = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double[][] sub = submatriz(matriz, i, j);
                double detSub = determinante(sub);
                cofact[i][j] = Math.pow(-1, i + j) * detSub;
            }
        }

        return cofact;
    }

    // ADJUNTA: transpuesta de la matriz de cofactores
    public static double[][] adjunta(double[][] matriz) {
        double[][] cofact = matrizCofactores(matriz);
        int n = cofact.length;
        double[][] adj = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                adj[i][j] = cofact[j][i]; // transponer
            }
        }

        return adj;
    }
}
