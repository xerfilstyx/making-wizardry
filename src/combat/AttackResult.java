package combat;

public record AttackResult(
        String attackerName,
        String targetName,
        boolean isHit,
        boolean isCritical,
        int damage,
        double multiplier,
        boolean isTargetKilled
) {
    // 레코드 내부에도 필요한 편의 메서드를 넣을 수 있음
    public boolean hasElementalAdvantage() {
        return multiplier > 1.0;
    }
}