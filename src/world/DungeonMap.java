package world;

import java.util.List;

// 텍스트 라인들을 2차원 배열로 품고, 벽 충돌 판정을 내려주는 전담 클래스

public class DungeonMap {

    private final char[][] grid;
    private final int width;
    private final int height;

    public DungeonMap(List<String> mapLines) {

        this.height = mapLines.size();
        this.width = mapLines.get(0).length();
        this.grid = new char[height][width];

        // 텍스트 라인을 2차원 배열로 변환하여 그리드 값에 삽입
        for (int y = 0; y < height; y++) {
            String line = mapLines.get(y);
            for (int x = 0; x < width; x++) {
                this.grid[y][x] = line.charAt(x);
            }
        }

    }

    // 유효한 좌표계 검증 메서드
    public boolean isWalkable(int x, int y) {

        // 맵의 바깥인지를 검증
        if (x < 0 || y < 0 || x >= width || y >= height) return false;

        // 맵의 안이라면 벽(문자 #)인지 아닌지를 검증
        return grid[y][x] != '#';

    }

    // 맵 디버깅용 출력 메서드 (플레이어 위치를 'P'로 표시)
    public void printDungeonMap(int playerX, int playerY) {

        System.out.println("\n🗺️ [던전 미니맵]");

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (x == playerX && y == playerY) {
                    System.out.print("P "); // 플레이어 현재 위치!
                } else {
                    System.out.print(grid[y][x] + " ");
                }
            }

            System.out.println();
        }

    }

}
