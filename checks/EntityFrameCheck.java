package Screen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EntityFrameCheck {
    public static void main(String[] args) {
        List<Integer> entities = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4, 5));
        List<Integer> updated = new ArrayList<>();
        List<Integer> disposed = new ArrayList<>();
        EntityFrame.tick(entities, x -> x < 2 || x > 3, disposed::add, updated::add);
        if (!disposed.equals(Arrays.asList(0, 1, 4, 5))
                || !updated.equals(Arrays.asList(2, 3)) || !entities.equals(updated)) {
            throw new AssertionError("Every entity must be processed exactly once");
        }
        EntityFrame.tick(entities, x -> true, disposed::add, updated::add);
        if (!entities.isEmpty() || disposed.size() != 6) throw new AssertionError();
        System.out.println("EntityFrame: adjacent removals, order and empty state passed");
    }
}
