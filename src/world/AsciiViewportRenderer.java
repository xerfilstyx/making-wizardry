package world;

public class AsciiViewportRenderer {

    public static void render(DungeonMap map, int px, int py, Direction dir) {

        int frontX = px + dir.getDx();
        int frontY = py + dir.getDy();
        int front2X = px + 2 * dir.getDx();
        int front2Y = py + 2 * dir.getDy();

        if (!map.isWalkable(frontX, frontY)) {

            System.out.println(
                    "+-----------------------------------+\n" +
                    "|  # # # # # # # # # # # # # # # #  |\n" +
                    "|  #                             #  |\n" +
                    "|  #      [ 단 단 한  돌 벽 ]      #  |\n" +
                    "|  #                             #  |\n" +
                    "|  # # # # # # # # # # # # # # # #  |\n" +
                    "+-----------------------------------+");

        }

        if (map.isWalkable(frontX, frontY) && !map.isWalkable(front2X, front2Y)) {

            System.out.println(
                    "+------------------------------------+\n" +
                    "|\\                                 /|\n" +
                    "| \\       +---------------+       / |\n" +
                    "|  \\      |               |      /  |\n" +
                    "|   \\     |   [먼 돌벽]    |     /   |\n" +
                    "|    \\    |               |    /    |\n" +
                    "|     \\   +---------------+   /     |\n" +
                    "|      \\                     /      |\n" +
                    "+------------------------------------+");

        }

        if (map.isWalkable(frontX, frontY) && map.isWalkable(front2X, front2Y)) {

            System.out.println(
                    "+------------------------------------+\n" +
                    "|\\                                 /|\n" +
                    "| \\                               / |\n" +
                    "|  \\           .....             /  |\n" +
                    "|   \\          .   .            /   |\n" +
                    "|    \\         .....           /    |\n" +
                    "|     \\                       /     |\n" +
                    "|      \\                     /      |\n" +
                    "+------------------------------------+");

        }

    }

}
