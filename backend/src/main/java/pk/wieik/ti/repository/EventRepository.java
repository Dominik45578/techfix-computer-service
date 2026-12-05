package pk.wieik.ti.repository;

import pk.wieik.ti.model.Event;
import pk.wieik.ti.model.EventType;

import java.util.List;

/** {@code update} zapisuje tylko {@code processedAt}; reszta zdarzenia po zapisie się nie zmienia. */
public interface EventRepository extends CrudRepository<Event> {

    /** Najstarsze zdarzenia czekające na wysyłkę. */
    List<Event> findPending(int limit);

    /** Czy po zdarzeniu {@code afterId} czeka nowsze zdarzenie tego samego typu dla tego samego rekordu. */
    boolean existsNewerPending(EventType type, long referenceId, long afterId);
}
