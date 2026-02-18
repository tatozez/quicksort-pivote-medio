import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;

public class QuickSortPivotComparison {

    static final int[] SIZES = {1000, 3000, 10000, 30000, 100000};
    static final int WARMUP_RUNS = 5;
    static final int MEASURE_RUNS = 10;
    static final long SEED = 123456789L;

    enum DataType { RANDOM, SORTED, REVERSED }

    // QuickSort ORIGINAL (pivote al final)
    public static void quickSortLastPivot(int[] a) {
        quickSortLastPivot(a, 0, a.length - 1);
    }

    private static void quickSortLastPivot(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int p = partition(a, lo, hi);
        quickSortLastPivot(a, lo, p - 1);
        quickSortLastPivot(a, p + 1, hi);
    }

    private static int partition(int[] a, int lo, int hi) {
        int pivot = a[hi];
        int i = lo - 1;
        for (int j = lo; j < hi; j++) {
            if (a[j] <= pivot) {
                i++;
                swap(a, i, j);
            }
        }
        swap(a, i + 1, hi);
        return i + 1;
    }

    // QuickSort ALTERNATIVO (pivote medio)
    public static void quickSortMiddlePivot(int[] a) {
        quickSortMiddlePivot(a, 0, a.length - 1);
    }

    private static void quickSortMiddlePivot(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        swap(a, mid, hi);
        int p = partition(a, lo, hi);
        quickSortMiddlePivot(a, lo, p - 1);
        quickSortMiddlePivot(a, p + 1, hi);
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    private static int[] createArray(int n, DataType type, Random rnd) {
        int[] a = new int[n];
        switch (type) {
            case RANDOM -> { for (int i = 0; i < n; i++) a[i] = rnd.nextInt(); }
            case SORTED -> { for (int i = 0; i < n; i++) a[i] = i; }
            case REVERSED -> { for (int i = 0; i < n; i++) a[i] = n - i; }
        }
        return a;
    }

    private static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++)
            if (a[i - 1] > a[i]) return false;
        return true;
    }

    private static double measure(int[] base, boolean middle) {
        for (int i = 0; i < WARMUP_RUNS; i++) {
            int[] c = Arrays.copyOf(base, base.length);
            if (middle) quickSortMiddlePivot(c); else quickSortLastPivot(c);
        }

        long total = 0;
        for (int i = 0; i < MEASURE_RUNS; i++) {
            int[] c = Arrays.copyOf(base, base.length);
            long t0 = System.nanoTime();
            if (middle) quickSortMiddlePivot(c); else quickSortLastPivot(c);
            long t1 = System.nanoTime();
            if (!isSorted(c)) throw new RuntimeException("No ordenó");
            total += (t1 - t0);
        }
        return (total / MEASURE_RUNS) / 1_000_000.0;
    }

    public static void main(String[] args) throws IOException {
        Random rnd = new Random(SEED);
        FileWriter fw = new FileWriter("resultados_quicksort.csv");
        fw.write("tipo,n,algoritmo,tiempo_ms\n");

        for (DataType type : DataType.values()) {
            for (int n : SIZES) {
                int[] base = createArray(n, type, rnd);
                double t1 = measure(base, false);
                double t2 = measure(base, true);

                fw.write(type + "," + n + ",Original," + t1 + "\n");
                fw.write(type + "," + n + ",PivoteMedio," + t2 + "\n");

                System.out.println(type + " n=" + n + " OK");
            }
        }
        fw.close();
        System.out.println("CSV generado correctamente");
    }
}
