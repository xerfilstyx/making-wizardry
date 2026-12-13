package gui;

import state.GameContext;
import world.*;

import javax.swing.*;
import java.awt.*;

public class DungeonCanvas extends JPanel {

    private final GameContext context;

    public DungeonCanvas(GameContext context) {
        this.context = context;
        this.setPreferredSize(new Dimension(800, 600));
        this.setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. 천장과 바닥 영역(세로 0 ~ 450)
        g2d.setColor(new Color(25, 25, 36));        // 어두운 천장
        g2d.fillRect(0, 0, 800, 225);      // x, y, width, height
        g2d.setColor(new Color(40, 35, 30));        // 돌 바닥
        g2d.fillRect(0, 225, 800, 225);

        // 2. 거리별 타일 벽 검사
        DungeonMap map = context.getDungeonMap();
        Direction dir = context.getPlayerDirection();
        int px = context.getPlayerX();
        int py = context.getPlayerY();

        int frontX = px + dir.getDx();
        int frontY = py + dir.getDy();
        int front2X = px + dir.getDx() * 2;
        int front2Y = py + dir.getDy() * 2;

        boolean wall1 = !map.isWalkable(frontX, frontY);
        boolean wall2 = !map.isWalkable(front2X, front2Y);

        // 3. 2.5D 벽 그리기
        if (wall1) {

            // 거대한 정면 벽 그리기
            g2d.setColor(new Color(110, 110, 120)); // 벽면 기본색
            g2d.fillRect(100, 50, 600, 350);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(100, 50, 600, 350); // 외곽선

        } else if (wall2) {

            // 좌우 측면 사다리꼴 벽 + 먼 정면 벽
            // 좌측 벽 사다리꼴
            g2d.setColor(new Color(80, 80, 90));
            int[] leftX = {0, 200, 200, 0};
            int[] leftY = {0, 100, 350, 450};
            g2d.fillPolygon(leftX, leftY, 4);

            // 우측 벽 사다리꼴
            int[] rightX = {800, 600, 600, 800};
            int[] rightY = {0, 100, 350, 450};
            g2d.fillPolygon(rightX, rightY, 4);

            // 먼 정면 벽 사각형
            g2d.setColor(new Color(60, 60, 70)); // 원근감으로 더 어둡게!
            g2d.fillRect(200, 100, 400, 250);

        } else {

            // 소실점으로 빨려 들어가는 긴 복도
            g2d.setColor(new Color(80, 80, 90));
            g2d.fillPolygon(new int[]{0, 300, 300, 0}, new int[]{0, 150, 300, 450}, 4);
            g2d.fillPolygon(new int[]{800, 500, 500, 800}, new int[]{0, 150, 300, 450}, 4);
            g2d.setColor(Color.BLACK); // 복도 끝 깊은 어둠
            g2d.fillRect(300, 150, 200, 150);

        }

        // 4. 하단 HUD 정보창 (세로 450~600 영역)
        g2d.setColor(new Color(15, 15, 20));
        g2d.fillRect(0, 450, 800, 150);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        g2d.drawString("📍 현재 좌표: (" + px + ", " + py + ") | 시선: [" + dir.getDisplayName() + "]쪽", 30, 485);
        g2d.drawString("🎮 조작: [W] 전진  [S] 후진  [A] 좌회전  [D] 우회전", 30, 515);

    }

}
