// WeightedApproxSubstring.java
// Compile: javac WeightedApproxSubstring.java
// Run:     java WeightedApproxSubstring

import java.io.*;
import java.util.*;

public class WeightedApproxSubstring {

    public static class Result {
        public long bestScore;
        public int endI; // 1-based
        public int endJ; // 1-based
        public Result(long s, int i, int j) { bestScore = s; endI = i; endJ = j; }
    }

    private static long[][] DP_STORE = null;

    public static Result bestWeightedApproxSubstring(String S, String T, int[] weight, int delta) {
        int n = S.length();
        int m = T.length();
        if (n == 0 || m == 0) return new Result(Long.MIN_VALUE, -1, -1);

        long NEG_INF = Long.MIN_VALUE / 4;
        long[][] dp = new long[n+1][m+1];
        for (int i=0;i<=n;i++) Arrays.fill(dp[i], NEG_INF);

        long bestScore = NEG_INF;
        int bestI = -1, bestJ = -1;

        for (int i=1;i<=n;i++) {
            int idxS = S.charAt(i-1) - 'A';
            for (int j=1;j<=m;j++) {
                int idxT = T.charAt(j-1) - 'A';
                long v = (idxS == idxT) ? weight[idxS] : -delta;
                long extend = (dp[i-1][j-1] == NEG_INF) ? NEG_INF : dp[i-1][j-1] + v;
                long cur = Math.max(v, extend);
                dp[i][j] = cur;
                if (cur > bestScore) {
                    bestScore = cur;
                    bestI = i;
                    bestJ = j;
                }
            }
        }
        DP_STORE = dp;
        return new Result(bestScore, bestI, bestJ);
    }

    public static int[] extractSubstring(String S, String T, int[] weight, int delta, Result res) {
        if (res == null || res.endI <= 0 || res.endJ <= 0 || DP_STORE == null) return new int[]{-1,-1,0};
        long[][] dp = DP_STORE;
        int i = res.endI;
        int j = res.endJ;
        int length = 1;
        while (i > 1 && j > 1) {
            int idxS = S.charAt(i-1) - 'A';
            int idxT = T.charAt(j-1) - 'A';
            long v = (idxS == idxT) ? weight[idxS] : -delta;
            if (dp[i][j] == dp[i-1][j-1] + v) {
                i--; j--; length++;
            } else {
                break;
            }
        }
        return new int[]{i, j, length};
    }

    public static int[] englishFreqWeightsScaled() {
        return new int[] {
            817, 149, 278, 425, 1270, 223, 202, 609, 697, 15, 77, 403, 241,
            675, 751, 193, 10, 600, 633, 906, 276, 98, 236, 15, 202, 7
        };
    }

    public static String randomString(int len, Random rng) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            char c = (char)('A' + rng.nextInt(26));
            sb.append(c);
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        Random rng = new Random(123456);
        int[] wUniform = new int[26];
        Arrays.fill(wUniform, 1);
        int delta1 = 10;

        int[] wFreq = englishFreqWeightsScaled();
        int minW = Arrays.stream(wFreq).min().getAsInt();
        int maxW = Arrays.stream(wFreq).max().getAsInt();

        String csvFile1 = "scenario1_results.csv";
        String csvFile2 = "scenario2_results.csv";

        PrintWriter pw1 = new PrintWriter(new FileWriter(csvFile1));
        pw1.println("n,m,time_ms,best_score,startS,startT,length,subS,subT");

        PrintWriter pw2 = new PrintWriter(new FileWriter(csvFile2));
        pw2.println("delta,n,m,time_ms,best_score,startS,startT,length,subS,subT");

        int[][] sizes = { {200,200}, {200,500}, {200,1000}, {200,2000}, {200,5000},
                            {500,200}, {500,500}, {500,1000}, {500,2000}, {500,5000},
                            {1000,200}, {1000,500}, {1000,1000}, {1000,2000}, {1000,5000},
                            {2000,200}, {2000,500}, {2000,1000}, {2000,2000}, {2000,5000},
                            {5000,200}, {5000,500}, {5000,1000}, {5000,2000}, {5000,5000}
                        };

        for (int[] sz : sizes) {
            int n = sz[0], m = sz[1];
            String S = randomString(n, rng);
            String T = randomString(m, rng);

            // Scenario 1: Uniform weights, delta=10
            long t0 = System.nanoTime();
            Result r1 = bestWeightedApproxSubstring(S, T, wUniform, delta1);
            long t1 = System.nanoTime();
            long ms1 = (t1-t0)/1_000_000;
            int[] info1 = extractSubstring(S, T, wUniform, delta1, r1);
            String subS1 = info1[2] > 0 ? S.substring(info1[0]-1, info1[0]-1+info1[2]) : "";
            String subT1 = info1[2] > 0 ? T.substring(info1[1]-1, info1[1]-1+info1[2]) : "";
            pw1.println(n + "," + m + "," + ms1 + "," + r1.bestScore + "," +
                        info1[0] + "," + info1[1] + "," + info1[2] + "," +
                        subS1 + "," + subT1);
            System.err.println("Scenario1 n=" + n + " m=" + m + " time_ms=" + ms1 + " best=" + r1.bestScore);

            // Scenario 2: English freq weights, 10 delta values
            int numDeltas = 10;
            for (int k = 0; k < numDeltas; k++) {
                int delta2 = minW + k * (maxW - minW) / (numDeltas - 1);
                t0 = System.nanoTime();
                Result r2 = bestWeightedApproxSubstring(S, T, wFreq, delta2);
                t1 = System.nanoTime();
                long ms2 = (t1-t0)/1_000_000;
                int[] info2 = extractSubstring(S, T, wFreq, delta2, r2);
                String subS2 = info2[2] > 0 ? S.substring(info2[0]-1, info2[0]-1+info2[2]) : "";
                String subT2 = info2[2] > 0 ? T.substring(info2[1]-1, info2[1]-1+info2[2]) : "";
                pw2.println(delta2 + "," + n + "," + m + "," + ms2 + "," + r2.bestScore + "," +
                            info2[0] + "," + info2[1] + "," + info2[2] + "," +
                            subS2 + "," + subT2);
                System.err.println("Scenario2 n=" + n + " m=" + m + " delta=" + delta2 + " time_ms=" + ms2 + " best=" + r2.bestScore);
            }
        }

        pw1.close();
        pw2.close();
        System.out.println("Scenario1 results saved to " + csvFile1);
        System.out.println("Scenario2 results saved to " + csvFile2);
    }
}
