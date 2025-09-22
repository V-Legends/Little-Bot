import java.util.*;

public class MyBot extends Bot 
{

    private List<int[]> currentPath = new ArrayList<>();

    public MyBot(int[][] shipMap) 
    {
        super(shipMap);
        senseSurroundings();
    }

    @Override
    public void move() 
    {
        //Tries to explore adjacent unknown cells
        for (int[] n : getCardinalNeighbors(x, y)) 
        {
            int nx = n[0], ny = n[1];
            if (knownMap[nx][ny] == UNKNOWN) {
                boolean success = canMove(nx, ny);
                updateKnown(nx, ny, success);
                if (success) senseSurroundings();
                return;
            }
        }

        //tries closest unknown
        if (currentPath == null || currentPath.isEmpty()) 
        {
            int[] target = findClosestUnknown();
            if (target == null) target = findFarthestUnknown(); 
            if (target != null) 
            {
                currentPath = bfs(knownMap, x, y, target[0], target[1]);
            }
        }

        if (currentPath != null && !currentPath.isEmpty()) 
        {
            int[] next = currentPath.remove(0);
            boolean success = canMove(next[0], next[1]);
            updateKnown(next[0], next[1], success);
            if (success) 
            {
                senseSurroundings();
            } else {
                currentPath.clear();
            }
        }
    }

    private void senseSurroundings() 
    {
        int[][] allDirs = 
        {
            {-1, -1}, {-1, 0}, {-1, 1},
            { 0, -1},          { 0, 1},
            { 1, -1}, { 1, 0}, { 1, 1}
        };

        for (int[] d : allDirs) 
        {
            int nx = x + d[0], ny = y + d[1];
            if (nx >= 0 && ny >= 0 && nx < size && ny < size) 
            {
                knownMap[nx][ny] = (trueMap[nx][ny] == OPEN) ? OPEN : BLOCKED;
            }
        }
    }

    private List<int[]> getCardinalNeighbors(int x, int y) 
    {
        List<int[]> neighbors = new ArrayList<>();
        int[][] dirs = { {-1,0}, {1,0}, {0,-1}, {0,1} };
        for (int[] d : dirs) 
        {
            int nx = x + d[0], ny = y + d[1];
            if (nx >= 0 && ny >= 0 && nx < size && ny < size)
                neighbors.add(new int[]{nx, ny});
        }
        return neighbors;
    }
}