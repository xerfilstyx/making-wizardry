package world;

public enum Direction {

    NORTH(0, -1, "북"),
    EAST(1, 0, "동"),
    SOUTH(0, 1, "남"),
    WEST(-1, 0, "서");

    private final int dx;
    private final int dy;
    private final String displayName;

    Direction(int dx, int dy, String displayName) {
        this.dx = dx;
        this.dy = dy;
        this.displayName = displayName;
    }

    // 오른쪽으로 90도 고개 돌리기: 북(0) ➔ 동(1) ➔ 남(2) ➔ 서(3) ➔ 북(0)으로 순번이 정해지므로, (현재번호 + 1) % 4
    public Direction turnRight() {
        return values()[(ordinal() + 1) % 4];
    }

    // 왼쪽으로 90도 고개 돌리기: 북(0) ➔ 서(3) ➔ 남(2) ➔ 동(1) ➔ 북(0)으로 순번이 정해지므로, (현재번호 + 3) % 4
    public Direction turnLeft() {
        return values()[(ordinal() + 3) % 4];
    }

    public int getDx() { return dx; }
    public int getDy() { return dy; }
    public String getDisplayName() { return displayName; }

}
