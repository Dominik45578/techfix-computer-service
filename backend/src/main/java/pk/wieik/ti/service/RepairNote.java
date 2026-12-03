package pk.wieik.ti.service;

import pk.wieik.ti.model.RepairComment;

/** Notatka serwisu razem z podpisem autora ({@code null}, gdy konto autora usunięto). */
public record RepairNote(RepairComment comment, String authorName) {}
