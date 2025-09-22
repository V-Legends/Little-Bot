import java.util.*;

public class HardSensorBot extends Bot 
{
    private int k; 
    private int ratX = -1, ratY = -1;
    private boolean done = false;
    private List<int[]> currentPath = new ArrayList<>();
    private Set<String> candidateCells = new HashSet<>();
    private int senseCount = 0;

    public HardSensorBot(int[][] shipMap, int sensorRadius) 
    {
        super(shipMap);
        this.k = sensorRadius;
        initializeCandidateCells();
    }

    public HardSensorBot(int[][] shipMap, int ratX, int ratY, int sensorRadius) 
    {
        this(shipMap, sensorRadius);
        this.ratX = ratX;
        this.ratY = ratY;
    }

    public void setRatLocation(int x, int y) 
    {
        this.ratX = x;
        this.ratY = y;
    }

    public boolean isDone() 
    {
        return done;
    }

    public int getSenseCount() 
    {
        return senseCount;
    }

    private void initializeCandidateCells() 
    {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) 
            {
                if (trueMap[i][j] == OPEN && (i != x || j != y)) 
                {
                    candidateCells.add(i + "," + j);
                }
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

        boolean signal = sense();
        updateKnowledgeBase(signal);

        if (currentPath.isEmpty()) 
        {
            int[] next = getClosestCandidate();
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

    private int[] getClosestCandidate() 
    {
        int minDist = Integer.MAX_VALUE;
        int[] best = null;
        for (String cell : candidateCells) {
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
