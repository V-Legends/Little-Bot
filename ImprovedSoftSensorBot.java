import java.util.*;

public class ImprovedSoftSensorBot extends Bot 
{
    private double alpha;
    private double[][] belief;
    private int senseCount;
    private int moves;
    private int[] ratLocation;
    private int[] pos;
    private int[][] grid;
    private int stagnationCounter = 0;
    private final int SENSE_INTERVAL = 5;
    private final int STAGNATION_LIMIT = 8;
    private final int TOP_N = 5;
    private Set<String> visited = new HashSet<>();

    public ImprovedSoftSensorBot(int[][] grid, double alpha, int[] startPos) 
    {
        super(grid);
        this.grid = grid;
        this.alpha = alpha;
        this.pos = startPos;
        this.belief = new double[grid.length][grid[0].length];
        this.senseCount = 0;
        this.moves = 0;

        int openCells = 0;
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) 
            {
                if (grid[r][c] == 0) openCells++;
            }
        }

        double initProb = 1.0 / openCells;
        for (int r = 0; r < grid.length; r++) 
        {
            for (int c = 0; c < grid[0].length; c++)
             {
                belief[r][c] = (grid[r][c] == 0) ? initProb : 0.0;
            }
        }
    }

    public void setRatLocation(int r, int c) 
    {
        ratLocation = new int[]{r, c};
    }

    public int getMoves() 
    {
        return moves;
    }

    public int getSenseCount() 
    {
        return senseCount;
    }

    public boolean isDone() 
    {
        return Arrays.equals(pos, ratLocation);
    }

    public void move() 
    {
        if (isDone()) return;

        String key = pos[0] + "," + pos[1];
        if (visited.contains(key)) 
        {
            stagnationCounter++;
        } else {
            visited.add(key);
            stagnationCounter = 0;
        }

        if (moves % SENSE_INTERVAL == 0 || stagnationCounter > STAGNATION_LIMIT) 
        {
            boolean beep = softSense();
            updateBelief(beep);
        }

        int[] target = getBeliefCentroid(TOP_N);
        List<int[]> path = bfs(grid, pos[0], pos[1], target[0], target[1]);

        if (path != null && path.size() > 1) 
        {
            pos = path.get(1);
            moves++;
        } else {
            for (int[] d : new int[][]{{0, 1}, {1, 0}, {0, -1}, {-1, 0}}) 
            {
                int newR = pos[0] + d[0];
                int newC = pos[1] + d[1];
                if (isValid(newR, newC)) {
                    pos = new int[]{newR, newC};
                    moves++;
                    break;
                }
            }
        }
    }

    private boolean softSense() 
    {
        senseCount++;
        int dist = Math.abs(pos[0] - ratLocation[0]) + Math.abs(pos[1] - ratLocation[1]);
        double prob = Math.exp(-alpha * (dist - 1));
        return Math.random() < prob;
    }

    private void updateBelief(boolean beep) 
    {
        double[][] newBelief = new double[belief.length][belief[0].length];
        double total = 0;

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) 
            {
                if (grid[r][c] != 0) continue;

                int dist = Math.abs(pos[0] - r) + Math.abs(pos[1] - c);
                double likelihood = beep ? Math.exp(-alpha * (dist - 1)) : (1 - Math.exp(-alpha * (dist - 1)));
                newBelief[r][c] = belief[r][c] * likelihood;
                total += newBelief[r][c];
            }
        }

        if (total == 0) total = 1e-6;
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) 
            {
                belief[r][c] = newBelief[r][c] / total;
            }
        }
    }

    private int[] getBeliefCentroid(int topN) 
    {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Double.compare(belief[b[0]][b[1]], belief[a[0]][a[1]]));
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) 
            {
                if (grid[r][c] == 0) pq.offer(new int[]{r, c});
            }
        }

        int sumR = 0, sumC = 0, count = 0;
        while (!pq.isEmpty() && count < topN) 
        {
            int[] cell = pq.poll();
            sumR += cell[0];
            sumC += cell[1];
            count++;
        }
        return new int[]{sumR / count, sumC / count};
    }

    private boolean isValid(int r, int c) {
        return r >= 0 && r < grid.length && c >= 0 && c < grid[0].length && grid[r][c] == 0;
    }
}
