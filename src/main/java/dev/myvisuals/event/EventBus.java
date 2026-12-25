package dev.myvisuals.event;

import dev.myvisuals.MyVisualsClient;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Типизированная шина без рефлексии. Владелец нужен для массовой отписки. */
public final class EventBus {
    private record Listener(Object owner, Consumer<Object> action) {}

    private final Map<Class<?>, List<Listener>> listeners = new ConcurrentHashMap<>();

    public <T> void subscribe(Class<T> type, Object owner, Consumer<? super T> action) {
        listeners.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>())
                .add(new Listener(owner, event -> action.accept(type.cast(event))));
    }

    public void unsubscribe(Object owner) {
        listeners.values().forEach(list -> list.removeIf(l -> l.owner() == owner));
    }

    public void post(Object event) {
        List<Listener> list = listeners.get(event.getClass());
        if (list == null) return;
        for (Listener listener : list) {
            try {
                listener.action().accept(event);
            } catch (Exception e) {
                MyVisualsClient.LOGGER.error("Ошибка в обработчике {}", event.getClass().getSimpleName(), e);
            }
        }
    }
}
