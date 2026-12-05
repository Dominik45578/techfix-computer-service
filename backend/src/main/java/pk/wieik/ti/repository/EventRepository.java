package pk.wieik.ti.repository;

import pk.wieik.ti.model.Event;

/** {@code update} zapisuje tylko {@code processedAt}; reszta zdarzenia po zapisie się nie zmienia. */
public interface EventRepository extends CrudRepository<Event> {
}
