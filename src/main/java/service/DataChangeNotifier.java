package service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Simple application-wide event notifier for HMS data changes.
 * Pages such as Reports can listen here and refresh immediately after add,
 * edit, delete, booking, or CSV save operations.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public final class DataChangeNotifier {
    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    private DataChangeNotifier() {}

    /**
     * Registers a listener that should run whenever HMS data changes.
     */
    public static void addListener(Runnable listener) {
        if (listener != null) {
            LISTENERS.add(listener);
        }
    }

    /**
     * Removes a previously registered data-change listener.
     */
    public static void removeListener(Runnable listener) {
        LISTENERS.remove(listener);
    }

    /**
     * Notifies all listeners that patient, doctor, appointment, or related data changed.
     */
    public static void notifyDataChanged() {
        for (Runnable listener : LISTENERS) {
            listener.run();
        }
    }
}
