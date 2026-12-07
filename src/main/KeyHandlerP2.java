package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandlerP2 implements KeyListener {

    GamePanel gp;
    public boolean upPressed, downPressed, leftPressed, rightPressed, enterPressed, attackPressed, teleportPressed;

    //DEBUG
    boolean checkDrawTime = false;

    public KeyHandlerP2(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // TITLE STATE (MENU)
        if (gp.gameState == gp.titleState) {
            if (code == KeyEvent.VK_UP) upPressed = true;
            if (code == KeyEvent.VK_DOWN) downPressed = true;
            if (code == KeyEvent.VK_ENTER) enterPressed = true; // Confirma no menu
        }

        // PLAY STATE
        if (gp.gameState == gp.playState) {
            if (code == KeyEvent.VK_UP) upPressed = true;
            if (code == KeyEvent.VK_DOWN) downPressed = true;
            if (code == KeyEvent.VK_LEFT) leftPressed = true;
            if (code == KeyEvent.VK_RIGHT) rightPressed = true;

            if (code == KeyEvent.VK_L) teleportPressed = true;
            if (code == KeyEvent.VK_ENTER) enterPressed = true;

            // DEBUG
            if (code == KeyEvent.VK_T) {
                checkDrawTime = !checkDrawTime;
            }
            //ATAQUE/LUTA
            if (code == KeyEvent.VK_K) {
                if (!attackPressed) { // Só ataca se já não estiver atacando
                    attackPressed = true;
                }
            }
        }
        // DIALOGUE STATE
        else if (gp.gameState == gp.dialogueState) {
            if (code == KeyEvent.VK_ENTER) gp.gameState = gp.playState;
        }

    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        // TITLE STATE (MENU)
        if (gp.gameState == gp.titleState) {
            if (code == KeyEvent.VK_UP) upPressed = false;
            if (code == KeyEvent.VK_DOWN) downPressed = false;
            if (code == KeyEvent.VK_ENTER) enterPressed = false;
        }

        // PLAY STATE
        if (gp.gameState == gp.playState) {
            if (code == KeyEvent.VK_UP) upPressed = false;
            if (code == KeyEvent.VK_DOWN) downPressed = false;
            if (code == KeyEvent.VK_LEFT) leftPressed = false;
            if (code == KeyEvent.VK_RIGHT) rightPressed = false;
            if (code == KeyEvent.VK_L) teleportPressed = false;
            if (code == KeyEvent.VK_K) attackPressed = false;
        }



    }
}