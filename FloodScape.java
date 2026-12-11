import java.io.*;
import java.util.*;

public class FloodScape {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line).append(' ');
        StringTokenizer st = new StringTokenizer(sb.toString());
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        int B = Integer.parseInt(st.nextToken());
        int K = Integer.parseInt(st.nextToken());
        char[][] g = new char[n][];
        int sr = 0, sc = 0;
        for (int i = 0; i < n; i++) {
            g[i] = st.nextToken().toCharArray();
            for (int j = 0; j < m; j++) if (g[i][j] == 'S') { sr = i; sc = j; }
        }
        final int INF = Integer.MAX_VALUE;
        int[][][][] dist = new int[n][m][B + 1][1 << K];
        for (int[][][] a : dist) for (int[][] b : a) for (int[] c : b) Arrays.fill(c, INF);

        // state: {time, r, c, oxygen, mask}
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
        dist[sr][sc][B][0] = 0;
        pq.add(new int[]{0, sr, sc, B, 0});
        int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int t = cur[0], r = cur[1], c = cur[2], ox = cur[3], mask = cur[4];
            if (t > dist[r][c][ox][mask]) continue;
            if (g[r][c] == 'X') { System.out.print(t); return; }
            for (int d = 0; d < 4; d++) {
                int nr = r + dr[d], nc = c + dc[d];
                if (nr < 0 || nc < 0 || nr >= n || nc >= m) continue;
                char ch = g[nr][nc];
                if (ch == '#') continue;
                int cost = 1, nox = ox, nmask = mask;
                if (ch == 'M') cost = 3;
                else if (ch == 'F') {
                    if (ox < 1) continue;
                    cost = 2; nox = ox - 1;
                } else if (ch == 'O') {
                    nox = B;
                } else if (ch >= 'a' && ch < 'a' + K) {
                    nmask |= 1 << (ch - 'a');
                } else if (ch >= 'A' && ch < 'A' + K) {
                    if ((mask & (1 << (ch - 'A'))) == 0) continue;
                }
                int nt = t + cost;
                if (nt < dist[nr][nc][nox][nmask]) {
                    dist[nr][nc][nox][nmask] = nt;
                    pq.add(new int[]{nt, nr, nc, nox, nmask});
                }
            }
        }
        System.out.print(-1);
    }
}