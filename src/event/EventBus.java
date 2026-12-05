package event;

import java.util.ArrayList;
import java.util.List;

public class EventBus {

    // 이벤트 청취자(리스터) 목록
    private static final List<GameEventListener> listeners = new ArrayList<>();

    // 청취자 등록
    public static void register(GameEventListener listener) {
        listeners.add(listener);
    }

    // 전파 방송: 발생된 이벤트를 모든 청취자에게 전달
    public static void publish(GameEvent event) {
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }

}
