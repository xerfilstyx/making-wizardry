package combat;

import character.Character;

public record TurnEntry(

    Character actor,
    int initiative

) implements Comparable<TurnEntry> {

    @Override
    public int compareTo(TurnEntry other) {
        // 캐릭터의 주도력 점수를 비교하여 주도력이 높은 순서대로 정렬
        return Integer.compare(other.initiative, this.initiative);
    }

}