package character;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import item.*;
import exception.*;

public class Inventory {

    private final List<Item> items = new ArrayList<>();
    private final int capacity;     // 최대 슬롯 수

    public Inventory(int capacity) { this.capacity = capacity; }

    public void addItem(Item item) {
        if (items.size() >= capacity) {
            throw new GameRuleException(
                    ErrorCode.INVENTORY_FULL, "저장 공간이 가득 차 아이템을 넣을 수 없습니다."
            );
        }
        items.add(item);
    }

    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    public List<Item> getItems() { return Collections.unmodifiableList(items); }
    public int getCapacity() { return capacity; }

}
