package combat;

// 전투 조우시 전체 정보를 담는 불변 레코드

import character.Party;

public record Encounter(
        Party monsterParty, int totalExpReward  // 후에 전리품 등 추가가적인 컨텐츠도 도입 가능함
) {}
