package mn.csm311.lab12.task2;

/**
 * ДААЛГАВАР 2b: Null Object Pattern.
 *
 * Logger интерфэйсийг "юу ч хийхгүй" байдлаар хэрэгжүүлсэн. Үүнийг
 * хэрэглэснээр дуудлагч код `if (logger != null)` шалгалт хийх
 * шаардлагагүй болж, logger үргэлж байгаа гэж үзэж болно.
 */
public class NullLogger implements Logger {

    @Override
    public void log(String message) {
        // Зориуд юу ч хийхгүй — Null Object Pattern.
    }

    @Override
    public int logCount() {
        return 0;
    }
}
