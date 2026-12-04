package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: Мини bounded model checker.
 * Гүн 0..5 хүртэлх БҮХ event-ийн дарааллыг эхний бохь {0, 1, 3} тус бүрээр
 * гүйцэтгэж, I1-I3 инвариантуудыг шалгана. Гүнийг өсгөж хайдаг тул
 * эхний олдсон зөрчил нь хамгийн богино сөрөг жишээ болно.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] STARTS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантуудын нэрс (хоосон бол зөрчилгүй). */
    static String violations(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) v.add("I1");
        if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0)) v.add("I2");
        if (m.hasCoin() != (m.getState() == GumballMachine.State.READY)) v.add("I3");
        return String.join(",", v);
    }

    static String describe(int[] seq) {
        List<String> names = new ArrayList<>();
        for (int e : seq) names.add(EVENTS[e]);
        return names.isEmpty() ? "<хоосон>" : String.join(" -> ", names);
    }

    @Test
    void allSequencesUpToDepth5_keepInvariants() {
        int checked = 0, checkedNonEmpty = 0, violating = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {          // iterative deepening
            int combos = (int) Math.pow(EVENTS.length, depth);
            int depthViolations = 0;
            for (int start : STARTS) {
                for (int code = 0; code < combos; code++) {
                    int[] seq = new int[depth];                      // code -> 4-тын тооллын дараалал
                    for (int i = depth - 1, c = code; i >= 0; i--, c /= EVENTS.length) {
                        seq[i] = c % EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(start);
                    for (int e : seq) apply(m, e);
                    checked++;
                    if (depth > 0) checkedNonEmpty++;

                    String bad = violations(m);
                    if (!bad.isEmpty()) {
                        violating++;
                        depthViolations++;
                        if (shortest == null) {
                            shortest = "эхний бохь=" + start + ", дараалал=[" + describe(seq) + "]"
                                    + ", зөрчил=" + bad
                                    + " (state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ")";
                        }
                    }
                }
            }
            System.out.printf("гүн %d: %d дараалал x %d эхлэл, зөрчилтэй %d%n",
                    depth, combos, STARTS.length, depthViolations);
        }

        System.out.println("Шалгасан нийт гүйцэтгэл (гүн 0-5): " + checked);
        System.out.println("Хоосон бус дараалал: " + checkedNonEmpty);
        System.out.println("Зөрчилтэй дараалал: " + violating);
        System.out.println("Хамгийн богино сөрөг жишээ: " + (shortest == null ? "байхгүй" : shortest));

        assertEquals(4095, checked, "бүх дарааллыг шалгаагүй");
        assertEquals(0, violating, "Инвариант зөрчигдсөн. Хамгийн богино сөрөг жишээ: " + shortest);
    }
}
