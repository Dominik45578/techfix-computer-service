package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.RepairComment;
import pk.wieik.ti.service.RepairNote;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/** {@code createdAt} ze strefą (UTC), żeby przeglądarka pokazała czas lokalny. Z dokładnością do sekundy, jak w bazie. */
public record TicketNoteResponse(long id, String type, String content, Long technicianId, String technician,
                                 OffsetDateTime createdAt) {
    public static TicketNoteResponse from(RepairNote note) {
        RepairComment comment = note.comment();
        return new TicketNoteResponse(comment.id(), ApiNames.noteType(comment.kind()), comment.content(),
                comment.authorId(), note.authorName(),
                comment.createdAt().truncatedTo(ChronoUnit.SECONDS).atOffset(ZoneOffset.UTC));
    }
}
