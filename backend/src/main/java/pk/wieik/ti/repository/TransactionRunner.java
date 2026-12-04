package pk.wieik.ti.repository;

import java.util.function.Supplier;

public interface TransactionRunner {

    /** Zatwierdza po poprawnym zakończeniu, wycofuje przy każdym wyjątku. Zagnieżdżenie dołącza do bieżącej. */
    <T> T inTransaction(Supplier<T> work);

    default void runInTransaction(Runnable work) {
        inTransaction(() -> {
            work.run();
            return null;
        });
    }
}
