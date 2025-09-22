import java.util.*;

public class ImprovedHardSensorBot extends Bot 
{
    private Set<String> candidateCells = new HashSet<>();
    private int k; // sensor radius
    private List<int[]> currentPath = new ArrayList<>();
    private int ratX = -1, ratY = -1;
    private boolean done = false;
    private int senseCount = 0;

    public ImprovedHardSensorBot(int[][] shipMap, int sensorRadius) 
    {
        super(shipMap);
        this.k = sensorRadius;
        initializeCandidateCells();
    }

    private void initializeCandidateCells() 
    {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (trueMap[i][j] == OPEN && (i != x || j != y)) 
                {
                    candidateCells.add(i + "," + j);
                }
            }
        }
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

    public int getSenseCount() 
    {
        return senseCount;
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

        boolean signal = sense();
        updateKnowledgeBase(signal);

        if (currentPath.isEmpty()) 
        {
            int[] next = getBestCandidate();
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
        return dist <= k;
    }

    private void updateKnowledgeBase(boolean signal) 
    {
        Set<String> updated = new HashSet<>();
        for (String cell : candidateCells) {
            String[] parts = cell.split(",");
            int cx = Integer.parseInt(parts[0]);
            int cy = Integer.parseInt(parts[1]);
            int d = Math.abs(cx - x) + Math.abs(cy - y);
            if ((signal && d <= k) || (!signal && d > k)) 
            {
                updated.add(cell);
            }
        }
        candidateCells = updated;
    }

    private int[] getBestCandidate() 
    {
        int minDist = Integer.MAX_VALUE;
        int[] best = null;
        for (String cell : candidateCells) 
        {
            String[] parts = cell.split(",");
            int cx = Integer.parseInt(parts[0]);
            int cy = Integer.parseInt(parts[1]);
            int dist = Math.abs(cx - x) + Math.abs(cy - y);
            if (dist < minDist) 
            {
                minDist = dist;
                best = new int[]{cx, cy};
            }
        }
        return best;
    }
}
