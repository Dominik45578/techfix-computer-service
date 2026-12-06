package pk.wieik.ti.repository;

import pk.wieik.ti.model.Event;
import pk.wieik.ti.model.EventType;

import java.util.List;

/**
 * Każde zapisane zdarzenie czeka na wysyłkę; scheduler usuwa je po wysłaniu.
 * Zdarzenia się nie zmieniają, więc {@code update} nie jest obsługiwane.
 */
public interface EventRepository extends CrudRepository<Event> {

    /** Najstarsze zdarzenia czekające na wysyłkę. */
    List<Event> findOldest(int limit);

    /** Czy po zdarzeniu {@code afterId} czeka nowsze zdarzenie tego samego typu dla tego samego rekordu. */
    boolean existsNewer(EventType type, long referenceId, long afterId);

    boolean existsNewerForUser(EventType type, long userId, long afterId);
}
