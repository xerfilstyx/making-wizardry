package combat;

// 탐험 모드에서 호출할 서비스로, 몬스터 조우(인카운터)시 파티 생성 등의 기능 담당

import character.*;
import character.Character;

public class EncounterService {

    public static Encounter generateEncounter(int floor) {

        Party monsterParty = new Party();
        MonsterType[] pool = MonsterType.values();      // 전체 몬스터 설계도 풀
        int totalExpReward = 0;     // 전체 몬스터들의 합산 경험치

        // 던전 층수에 따라 무작위(1~3마리 + 층수, 최대 6마리) 적 스폰 카운트
        int maxSpawn = Math.min(6, 3 + floor);
        int spawnCount = 1 + (int) (Math.random() * maxSpawn);

        for (int i = 0; i < spawnCount; i++) {

            // 설계도 풀에서 랜덤한 하나의 몬스터 선택
            int randomIndex = (int) (pool.length * Math.random());
            MonsterType chosenType = pool[randomIndex];

            // 선택된 몬스터 설계도(타입)를 공장에 전달하여 몬스터를 생성하고, 몬스터 파티에 추가
            Character monster = MonsterFactory.create(chosenType);
            monsterParty.addMember(monster);
            // 각 몬스터의 보상 경험치값 계산
            totalExpReward += chosenType.getExpReward();

        }

        return new Encounter(monsterParty, totalExpReward);

    }

}
