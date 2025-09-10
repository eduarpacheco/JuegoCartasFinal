import java.util.Random;
import javax.swing.JPanel;

public class Jugador {

    private final int TOTAL_CARTAS = 10;
    private final int MARGEN = 10;
    private final int SEPARACION = 40;
    private Carta[] cartas = new Carta[TOTAL_CARTAS];
    private Random r = new Random();

    public void repartir() {
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            cartas[i] = new Carta(r);
        }
    }

    public void mostrar(JPanel pnl) {
        pnl.removeAll();
        int posicion = MARGEN + TOTAL_CARTAS * SEPARACION;

        for (Carta carta : cartas) {
            carta.mostrar(pnl, posicion, MARGEN);
            posicion -= SEPARACION;
        }
        
        pnl.repaint();
    }

    public String getGrupos() {
        String[] resultados = {"Grupos encontrados:\n", "", "\nCartas que sobran:\n", ""};
        int[][] contadores = new int[4][NombreCarta.values().length];
        int puntos = 0;
        
        /* Aqui se lleva el conteo de las cartas que le salieron al jugador */
        for(Carta carta : cartas){
            if(carta.getPinta().ordinal() == 0){
                contadores[0][carta.getNombre().ordinal()]++;
            }else if(carta.getPinta().ordinal() == 1){
                contadores[1][carta.getNombre().ordinal()]++;
            }else if(carta.getPinta().ordinal() == 2){
                contadores[2][carta.getNombre().ordinal()]++;
            }else{
                contadores[3][carta.getNombre().ordinal()]++;
            }
        }

        int[][] restantes = new int[4][13];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 13; j++) {
                restantes[i][j] = contadores[i][j];
            }
        }

        /* Aqui se calculan los grupos que no son escalera */
        for(int j=0; j<13; j++){
            int grupito = 0;
            for(int i=0; i<4; i++){
                if(contadores[i][j] > 0){
                    grupito += contadores[i][j];
                } 
            }
            if (grupito >= 2) {            
                resultados[1] += Grupo.values()[grupito] + " de " + NombreCarta.values()[j] + "\n";

                int porUsar = grupito;
                for (int i = 0; i < 4 && porUsar > 0; i++) {
                    while (restantes[i][j] > 0 && porUsar > 0) {
                        restantes[i][j]--;
                        porUsar--;
                    }
                }                
            }
        }

        /* Aqui se calculan las escaleras */
        for(int i=0; i<4; i++){
            int cont = 0;
            int inicio = -1;

            for(int j=0; j<13; j++){
                if(contadores[i][j] > 0){
                    if(cont == 0) inicio = j;
                    cont++;
                }else{
                    if(cont >= 2){
                        resultados[1] += Grupo.values()[cont] + " de " + Pinta.values()[i] + " de " + NombreCarta.values()[inicio] + " a "+ 
                        NombreCarta.values()[j-1] + "\n";

                        for (int k = inicio; k <= j-1; k++) {
                            if (restantes[i][k] > 0) restantes[i][k]--;
                        }
                    }
                    cont=0;
                }
            }

            // Caso de cuando la escalera termina en King
            if(cont >= 2){
                resultados[1] += Grupo.values()[cont] + " de " + Pinta.values()[i] + " de " + NombreCarta.values()[inicio] + " a "+ 
                        NombreCarta.values()[12] + "\n";
                
                for (int k = inicio; k <= 12; k++) {
                    if (restantes[i][k] > 0) restantes[i][k]--;
                }
            }
        }

        /* Aqui se calcula el puntaje con base en las cartas que sobran */
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 13; j++) {
                while (restantes[i][j] > 0) {
                    resultados[3] += NombreCarta.values()[j] + " de " + Pinta.values()[i] + "\n";

                    if(j==0 || j>=10){ puntos += 10; }
                    else{ puntos += j+1; }

                    restantes[i][j]--;
                }
            }
        }

        String resultado = "";
        for(int i=0; i<4; i++){
            if(resultados[i]!=""){
                resultado += resultados[i];
            }else{
                resultado += "Ninguno\n";
            }
        }
        resultado += "\nPuntaje:\n" + puntos;

        return resultado;
    }

}
