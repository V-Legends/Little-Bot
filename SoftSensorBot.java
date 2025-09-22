import java.util.*;

public class SoftSensorBot extends Bot 
{
    private double[][] probMap;
    private double alpha;
    private int ratX = -1, ratY = -1;
    private boolean done = false;
    private int senseCount = 0;
    private List<int[]> currentPath = new ArrayList<>();

    public SoftSensorBot(int[][] shipMap, double alpha) 
    {
        super(shipMap);
        this.alpha = alpha;
        probMap = new double[size][size];
        initializeProbMap();
    }

    public void setRatLocation(int rx, int ry) 
    {
        this.ratX = rx;
        this.ratY = ry;
    }

    public boolean isDone() 
    {
        return done;
    }

    public int getMoves() 
    {
        return moves;
    }

    public int getSenseCount() 
    {
        return senseCount;
    }

    private void initializeProbMap()
     {
        double total = 0.0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) 
            {
                if (trueMap[i][j] == OPEN && (i != x || j != y))
                 {
                    probMap[i][j] = 1.0;
                    total += 1.0;
                }
            }
        }
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) 
            {
                probMap[i][j] /= total;
            }
        }
    }

    @Override
    public void move()
     {
        if (done) return;
        if (x == ratX && y == ratY)
         {
            done = true;
            return;
        }

        boolean beep = sense();
        updateProbabilities(beep);

        if (currentPath.isEmpty()) 
        {
            int[] next = getHighestProbCell();
            if (next != null) 
            {
                currentPath = bfs(trueMap, x, y, next[0], next[1]);
                if (currentPath == null) currentPath = new ArrayList<>();
            }
        }

        if (!currentPath.isEmpty()) 
        {
            int[] next = currentPath.remove(0);
            updateKnown(next[0], next[1], true);
        }
    }

    private boolean sense() 
    {
        senseCount++;
        int dist = Math.abs(x - ratX) + Math.abs(y - ratY);
        if (dist == 0) {
            done = true;
            return true;
        }
        double prob = Math.exp(-alpha * (dist - 1));
        return Math.random() < prob;
    }

    private void updateProbabilities(boolean beep) 
    {
        double[][] newProb = new double[size][size];
        double total = 0.0;

        for (int i = 0; i < size; i++) 
        {
            for (int j = 0; j < size; j++) 
            {
                if (trueMap[i][j] != OPEN || (i == x && j == y)) continue;
                int d = Math.abs(i - x) + Math.abs(j - y);
                double p = Math.exp(-alpha * (d - 1));
                if (!beep) p = 1 - p;
                newProb[i][j] = probMap[i][j] * p;
                total += newProb[i][j];
            }
        }

        for (int i = 0; i < size; i++) 
        {
            for (int j = 0; j < size; j++) 
            {
                probMap[i][j] = newProb[i][j] / total;
            }
        }
    }

    private int[] getHighestProbCell() 
    {
        double maxProb = -1.0;
        int[] best = null;
        for (int i = 0; i < size; i++) 
        {
            for (int j = 0; j < size; j++) 
            {
                if (probMap[i][j] > maxProb)
                 {
                    maxProb = probMap[i][j];
                    best = new int[]{i, j};
                }
            }
        }
        return best;
    }
}
