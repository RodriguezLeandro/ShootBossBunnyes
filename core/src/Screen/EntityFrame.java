package Screen;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Processes entities in level order, including adjacent removals. */
final class EntityFrame {
    private EntityFrame() {}

    static <T> void tick(List<T> entities, Predicate<T> expired,
                         Consumer<T> dispose, Consumer<T> update) {
        for (java.util.Iterator<T> it = entities.iterator(); it.hasNext();) {
            T entity = it.next();
            if (expired.test(entity)) {
                dispose.accept(entity);
                it.remove();
            } else {
                update.accept(entity);
            }
        }
    }
}
