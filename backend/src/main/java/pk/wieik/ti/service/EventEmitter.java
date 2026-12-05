package pk.wieik.ti.service;

import pk.wieik.ti.model.Event;
import pk.wieik.ti.model.EventType;
import pk.wieik.ti.model.Repair;
import pk.wieik.ti.repository.EventRepository;

/**
 * Zapisuje zdarzenia, po których scheduler wysyła powiadomienia e-mail. Wywołany w transakcji serwisu
 * zapisuje zdarzenie razem ze zmianą: wycofanie transakcji wycofuje też zdarzenie.
 */
public final class EventEmitter {
    private final EventRepository events;

    public EventEmitter(EventRepository events) {
        this.events = events;
    }

    public void emit(EventType type, long userId) {
        events.insert(Event.of(type, userId));
    }

    /** Powiadomienie o zgłoszeniu idzie do klienta, który je złożył. */
    public void emit(EventType type, Repair repair) {
        events.insert(Event.of(type, repair.userId(), repair.id()));
    }
}
