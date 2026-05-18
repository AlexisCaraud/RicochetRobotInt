package ricochetRobot;

public final class BitBoard {

    public static long[] create() {
        return new long[4];
    }

    public static void set(long[] b, int x, int y) {
        int idx = x * 16 + y;
        b[idx / 64] |= (1L << (idx % 64));
    }

    public static void clear(long[] b, int x, int y) {
        int idx = x * 16 + y;
        b[idx / 64] &= ~(1L << (idx % 64));
    }

    public static boolean contains(long[] b, int x, int y) {
        int idx = x * 16 + y;
        return (b[idx / 64] & (1L << (idx % 64))) != 0;
    }

    public static void copy(long[] src, long[] dst) {
        System.arraycopy(src, 0, dst, 0, 4);
    }
}