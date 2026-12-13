package gui;

import state.GameContext;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class DungeonWindow extends JFrame {

    public DungeonWindow(GameContext context) {

        // 윈도우 창 기본 설정
        this.setTitle("★ WIZARDRY 8 2.5D ENGINE ★");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);

        // 도화지 부착
        DungeonCanvas canvas = new DungeonCanvas(context);
        this.add(canvas);
        this.pack();
        this.setLocationRelativeTo(null);

        // 실시간 조작 키보드 리스너
        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W -> context.processInput("W");
                    case KeyEvent.VK_S -> context.processInput("S");
                    case KeyEvent.VK_A -> context.processInput("A");
                    case KeyEvent.VK_D -> context.processInput("D");
                    case KeyEvent.VK_M -> context.processInput("MAP");
                    case KeyEvent.VK_R -> context.processInput("REST");
                    case KeyEvent.VK_F -> context.processInput("FIGHT"); // 전투 중일 때 공격
                }
                // 키를 누를 때마다 화면을 즉시 다시 그립니다!
                canvas.repaint();
            }
        });

        // 화면에 창을 띄움 (맨 마지막 줄에 호출)
        this.setVisible(true);

    }

}
