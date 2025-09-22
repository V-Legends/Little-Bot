import java.util.*;

public class BasicBot extends Bot 
{
    private int strategy; // 1 = farthest, 2 = closest, 3 = custom
    private List<int[]> currentPath = new ArrayList<>();

    public BasicBot(int[][] shipMap, int strategy) 
    {
        super(shipMap);
        this.strategy = strategy;
    }

    @Override
    public void move() 
    {
        // chooses new target if current path is empty
        if (currentPath == null || currentPath.isEmpty()) 
        {
            int[] target = null;

            // chooses target based on strategy
            if (strategy == 1) 
            {
                target = findFarthestUnknown();
            } else if (strategy == 2) 
            {
                target = findClosestUnknown();
            } else if (strategy == 3) 
            {
                target = findClosestUnknown();
                if (target == null) target = findFarthestUnknown();
            }

            if (target != null) 
            {
                currentPath = bfs(knownMap, x, y, target[0], target[1]);
            }
        }

        if (currentPath != null && !currentPath.isEmpty()) 
        {
            int[] next = currentPath.remove(0);
            int nx = next[0], ny = next[1];

            boolean success = canMove(nx, ny);
            updateKnown(nx, ny, success);

            if (!success) 
            {
                currentPath.clear(); 
            }
        }
    }
}
