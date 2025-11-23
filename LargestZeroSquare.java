// LargestZeroSquare.java
// Compile: javac LargestZeroSquare.java
// Run:     java LargestZeroSquare

import java.io.*;
import java.util.*;

public class LargestZeroSquare {

    public static int[] largestZeroSquare(int[][] B) {
        int m = B.length;
        if (m == 0) return new int[]{0, -1, -1};
        int n = B[0].length;
        
        short[][] dp = new short[m+1][n+1]; // 1-based dp
        int maxK = 0, bestI = -1, bestJ = -1;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (B[i-1][j-1] == 0) {
                    short a = dp[i-1][j];
                    short b = dp[i][j-1];
                    short c = dp[i-1][j-1];
                    short val = (short)(1 + Math.min(a, Math.min(b, c)));
                    dp[i][j] = val;
                    if (val > maxK) {
                        maxK = val;
                        bestI = i;
                        bestJ = j;
                    }
                } else {
                    dp[i][j] = 0;
                }
            }
        }
        if (maxK == 0) return new int[]{0, -1, -1};
        int topRow = bestI - maxK + 1;
        int leftCol = bestJ - maxK + 1;
        return new int[]{maxK, topRow, leftCol}; // 1-based coordinates
    }

    public static int[][] randomBoolMatrix(int m, int n, double pOne, Random rng) {
        int[][] B = new int[m][n];
        for (int i=0;i<m;i++) {
            for (int j=0;j<n;j++) {
                B[i][j] = (rng.nextDouble() < pOne) ? 1 : 0;
            }
        }
        return B;
    }

        public static void main(String[] args) throws Exception {
        PrintWriter pw = new PrintWriter(new FileWriter("prob2_timings.csv"));
        pw.println("m,n,p_one,time_ms,k,mem_bytes_dp");
        Random rng = new Random(123456);
        double[] pOneVals = new double[] {0.2, 0.4, 0.6};
        int[][] sizes = new int[][] { {10,10}, {10,100}, {10,1000}, {100,1000}, {1000,1000} };
        for (double p : pOneVals) {
            for (int[] sz : sizes) {
                int m = sz[0], n = sz[1];
                int[][] B = randomBoolMatrix(m, n, p, rng);
                long t0 = System.nanoTime();
                int[] res = largestZeroSquare(B);
                long t1 = System.nanoTime();
                long ms = (t1 - t0) / 1_000_000;
                int k = res[0];
                long memBytes = (long)(m+1) * (long)(n+1) * (long)2; // short=2 bytes
                pw.println(m + "," + n + "," + p + "," + ms + "," + k + "," + memBytes);
                System.err.println(String.format("m=%d n=%d p=%.2f time_ms=%d k=%d mem=%d",
                    m, n, p, ms, k, memBytes));
            }
        }
        pw.close();
        System.out.println("Wrote prob2_timings.csv");
    }
}
