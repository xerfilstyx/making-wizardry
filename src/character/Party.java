package character;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import exception.*;

public class Party {

    private List<character.Character> members = new ArrayList<>();
    private static final int MAX_SIZE = 6;      // 최대 파티원 6명 제한

    public void addMember(character.Character character) {

        // 파티 정원이 꽉 찼다면 가입 실패 -> 예외 처리를 통해 bool 반환 부분 삭제
        if (members.size() >= MAX_SIZE) {
            throw new GameRuleException(
                    ErrorCode.PARTY_FULL, "파티 정원(" + getPartySize() + "명)이 초과되었습니다."
            );
        }
        
        // 파티 자리가 있다면 리스트에 캐릭터 추가 후 성공 반환 -> 예외 처리를 통해 bool 반환 부분 삭제
        members.add(character);

    }

    public boolean isAllWipedOut() {

        // 파티원 전원이 사망했는지를 검사하여 전멸한 경우에는 true, 한 명이라도 살아있다면 false 반환
        for (character.Character member : members) {
            if (member.isAlive()) { return false; }
        }

        return true;

    }

    public character.Character getFrontTarget() {

        // 0번 인덱스부터 순회하며, 가장 먼저 발견되는 생존해 있는(isAlive) 캐릭터를 찾아 반환하고, 없으면 null 반환
        for (character.Character member : members) {
            if (member.isAlive()) { return member; }
        }

        return null;

    }

    public List<character.Character> getMembers() { return Collections.unmodifiableList(members); }  // 외부에서 직접 수정하지 못하도록 unmodifiableList로 감싸서 반환
    public int getPartySize() { return MAX_SIZE; }

    public void printPartyStatus() {

        System.out.println("=== [파티 상태] ===");
        for (Character member : members) {
            String status = member.isAlive() ? "O" : "X";
            System.out.printf("[%s|%s] HP: (%d/%d), 기력: (%d/%d), 생존: (%s)\n",
                    member.getName(), member.getProfession().getDisplayName(),
                    member.getCurrentHp(), member.getEffectiveMaxHp(), member.getCurrentStamina(), member.getEffectiveMaxStamina(), status);
        }
        System.out.println("================");

    }

}