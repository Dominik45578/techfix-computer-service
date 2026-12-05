package pk.wieik.ti.model;

/**
 * Rodzaj zdarzenia; na jego podstawie scheduler wybiera, jakiego maila wysłać.
 * Zdarzenia REPAIR_* mają reference_id = id zgłoszenia. REPAIR_STATUS_CHANGED powstaje też przy
 * utworzeniu zgłoszenia: szablon wynika z aktualnego statusu (NEW = przyjęcie zgłoszenia).
 */
public enum EventType {
    USER_REGISTERED,
    PASSWORD_CHANGED,
    PASSWORD_RESET_REQUESTED,
    PROFILE_UPDATED,
    REPAIR_STATUS_CHANGED,
    REPAIR_COMMENT_ADDED,
    REPAIR_QUOTE_ADDED
}
