package SketchingTest;

import Sketching.*;

import java.util.Random;
import java.util.function.LongConsumer;

/**
 * Test helper only. A minimal canonical k-mer extractor, standing in for Part 1 (Kmers package),
 * so that Parts 2 and 3 can be tested on their own. In the real tool, Part 1 feeds the
 * SketchBuilder instead.
 * Encoding: A=0, C=1, G=2, T=3; k-mers containing other letters (e.g. N) are skipped.
 */
public final class TestKmers {
    private TestKmers() {
    }

    public static void forEachCanonical(String seq, int k, LongConsumer action) {
        final long mask = (k == 32) ? -1L : (1L << (2 * k)) - 1;
        long fwd = 0, rev = 0;
        int valid = 0; // number of valid letters at the end of the current window
        for (int i = 0; i < seq.length(); i++) {
            int c = switch (Character.toUpperCase(seq.charAt(i))) {
                case 'A' -> 0;
                case 'C' -> 1;
                case 'G' -> 2;
                case 'T' -> 3;
                default -> -1;
            };
            if (c < 0) {
                valid = 0;
                continue;
            }
            fwd = ((fwd << 2) | c) & mask; // append letter at the right
            rev = (rev >>> 2) | ((long) (3 - c) << (2 * (k - 1))); // prepend complement at the left
            if (++valid >= k)
                action.accept(Long.compareUnsigned(fwd, rev) <= 0 ? fwd : rev);
        }
    }

    public static Sketch sketch(String name, String seq, int k, int s) {
        var builder = new SketchBuilder(name, k, s);
        forEachCanonical(seq, k, builder::addKmer);
        return builder.build();
    }

    public static String randomDna(int length, long seed) {
        var random = new Random(seed);
        var sb = new StringBuilder(length);
        for (int i = 0; i < length; i++)
            sb.append("ACGT".charAt(random.nextInt(4)));
        return sb.toString();
    }

    /** substitute each position with probability rate by one of the three other letters */
    public static String mutate(String seq, double rate, long seed) {
        var random = new Random(seed);
        var sb = new StringBuilder(seq);
        for (int i = 0; i < sb.length(); i++) {
            if (random.nextDouble() < rate) {
                var old = sb.charAt(i);
                char c;
                do {
                    c = "ACGT".charAt(random.nextInt(4));
                } while (c == old);
                sb.setCharAt(i, c);
            }
        }
        return sb.toString();
    }

    public static String reverseComplement(String seq) {
        var sb = new StringBuilder(seq.length());
        for (int i = seq.length() - 1; i >= 0; i--)
            sb.append(switch (seq.charAt(i)) {
                case 'A' -> 'T';
                case 'C' -> 'G';
                case 'G' -> 'C';
                case 'T' -> 'A';
                default -> 'N';
            });
        return sb.toString();
    }
}