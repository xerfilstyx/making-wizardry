package item;

import character.Character;

public interface Usable {

    // 아이템의 작용(행동)으로 반드시 "사용"에 대응하는 구체적인 규약(메서드) 구현을 강제하는 인터페이스  
    void use(Character user);

}