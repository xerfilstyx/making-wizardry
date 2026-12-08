package world;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class DungeonLoader {

    public static List<String> loadMapLines(String filePath) {

        try {
            return Files.readAllLines(Path.of(filePath));
        } catch (Exception e) {
            System.out.println("❌ 맵 파일을 읽을 수 없어 기본 맵을 생성합니다: " + e.getMessage());
            // 파일이 없으면 기본 맵 반환 (방어적 코드)
            return List.of(
                    "#####",
                    "#S..#",
                    "#.###",
                    "#...E",
                    "#####"
            );
        }

    }

}
