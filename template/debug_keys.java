
import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

public class HelloJ2ME extends MIDlet {
    public void startApp() {
        Display.getDisplay(this).setCurrent(new DebugCanvas());
    }
    public void pauseApp() {}
    public void destroyApp(boolean unconditional) {}

    // O "Coração" do teste de botões
    class DebugCanvas extends Canvas {
		private String modelo = System.getProperty("microedition.platform");
		
        private String lastKey = "tu ta usando o: "+modelo;
        private int lastCode = 0;
        private String lastAction = "Nenhuma";

        protected void paint(Graphics g) {
            // Fundo Branco e Texto Preto
            g.setColor(255, 255, 255);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(0, 0, 0);

            g.drawString("DeUG DE CoNTRoLeES", 10, 20, 0);
            g.drawString("-------------------", 10, 35, 0);
            
            g.drawString("Tela: " + lastKey, 10, 60, 0);
            g.drawString("KeyCode: " + lastCode, 10, 80, 0);
            g.drawString("Ação J2ME: " + lastAction, 10, 100, 0);
            
            g.drawString("Useaos botões da sua UI!", 10, 140, 0);
        }

        protected void keyPressed(int keyCode) {
            lastCode = keyCode;
            
            // Mapeia o nome da tecla baseado no seu index.html
            switch(keyCode) {
                case 81: lastKey = "SOFT 1 (Q)"; break;
                case 87: lastKey = "SOFT 2 (W)"; break;
                case 38: lastKey = "PARA CIMA"; break;
                case 40: lastKey = "PARA BAIXO"; break;
                case 37: lastKey = "ESQUERDA"; break;
                case 39: lastKey = "DIREITA"; break;
                case 13: lastKey = "OK (ENTER)"; break;
                default: lastKey = "Outra: " + (char)keyCode;
            }

            // Traduz para as ações padrão de jogos J2ME
            int action = getGameAction(keyCode);
            switch(action) {
                case FIRE: lastAction = "FIRE / OK"; break;
                case UP: lastAction = "UP"; break;
                case DOWN: lastAction = "DOWN"; break;
                case LEFT: lastAction = "LEFT"; break;
                case RIGHT: lastAction = "RIGHT"; break;
                case GAME_A: lastAction = "GAME_A (SOFT 1)"; break;
                case GAME_B: lastAction = "GAME_B (SOFT 2)"; break;
                default: lastAction = "Sem Ação Direta";
            }

            repaint();
        }
    }
}

