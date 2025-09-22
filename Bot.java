import java.util.*;

public abstract class Bot 
{
    protected int[][] trueMap;  //real ship map 
    protected int[][] knownMap;  //what the bot has discovered
    protected int x, y;  // current bot position
    protected int size;
    protected int moves = 0;  // movement count

    public static final int UNKNOWN = -1;
    public static final int BLOCKED = 0;
    public static final int OPEN = 1;

    protected Random rand = new Random();
    protected int bfsNodeCount = 0; // tracks number of nodes processed in BFS

    public Bot(int[][] shipMap) 
    {
        this.trueMap = shipMap;
        this.size = shipMap.length;
        this.knownMap = new int[size][size];
        for (int[] row : knownMap)
            Arrays.fill(row, UNKNOWN);

        do 
        {
            x = rand.nextInt(size);
            y = rand.nextInt(size);
        } while (trueMap[x][y] != OPEN);

        // updates the internal map with current position
        knownMap[x][y] = OPEN;
    }

    public abstract void move();  // implement in subclasses

    public int getMoves() 
    {
        return moves;
    }

    public int getBfsNodeCount() 
    {
        return bfsNodeCount;
    }

    public int[][] getKnownMap() 
    {
        return knownMap;
    }

    public int[] getPosition() 
    {
        return new int[]{x, y};
    }

    protected boolean canMove(int nx, int ny) 
    {
        return nx >= 0 && ny >= 0 && nx < size && ny < size && trueMap[nx][ny] == OPEN;
    }

    protected void updateKnown(int nx, int ny, boolean success) 
    {
        if (success) 
        {
            x = nx;
            y = ny;
            knownMap[x][y] = OPEN;
        } else {
            knownMap[nx][ny] = BLOCKED;
        }
        moves++;
    }

    protected List<int[]> getNeighbors(int x, int y) 
    {
        List<int[]> neighbors = new ArrayList<>();
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : dirs) {
            int nx = x + d[0], ny = y + d[1];
            if (nx >= 0 && ny >= 0 && nx < size && ny < size) 
            {
                neighbors.add(new int[]{nx, ny});
            }
        }
        return neighbors;
    }

    public void printKnownMap() 
    {
        for (int i = 0; i < size; i++) 
        {
            for (int j = 0; j < size; j++) 
            {
                if (i == x && j == y) 
                {
                    System.out.print("B");
                } else if (knownMap[i][j] == OPEN) 
                {
                    System.out.print(".");
                } else if (knownMap[i][j] == BLOCKED) 
                {
                    System.out.print("#");
                } else {
                    System.out.print("?");
                }
            }
            System.out.println();
        }
    }

    // strategy 2, closest unknown cell from current position
    protected int[] findClosestUnknown() 
    {
        boolean[][] visited = new boolean[size][size];
        Queue<int[]> q = new LinkedList<>();
        q.add(new int[]{x, y});

        while (!q.isEmpty()) 
        {
            int[] curr = q.poll();
            int cx = curr[0], cy = curr[1];
            if (visited[cx][cy]) continue;
            visited[cx][cy] = true;

            for (int[] n : getNeighbors(cx, cy)) 
            {
                int nx = n[0], ny = n[1];
                if (!visited[nx][ny]) 
                {
                    if (knownMap[nx][ny] == UNKNOWN) 
                    {
                        return new int[]{nx, ny};
                    }
                    if (knownMap[nx][ny] == OPEN) 
                    {
                        q.add(new int[]{nx, ny});
                    }
                }
            }
        }
        return null; 
    }

    // strategy 1, farthest unknown cell from current position
    protected int[] findFarthestUnknown() 
    {
        boolean[][] visited = new boolean[size][size];
        Queue<int[]> q = new LinkedList<>();
        q.add(new int[]{x, y});

        int[] farthest = null;

        while (!q.isEmpty()) 
        {
            int[] curr = q.poll();
            int cx = curr[0], cy = curr[1];
            if (visited[cx][cy]) continue;
            visited[cx][cy] = true;

            for (int[] n : getNeighbors(cx, cy)) 
            {
                int nx = n[0], ny = n[1];
                if (!visited[nx][ny]) 
                {
                    if (knownMap[nx][ny] == UNKNOWN) 
                    {
                        farthest = new int[]{nx, ny};
                    }
                    if (knownMap[nx][ny] == OPEN) 
                    {
                        q.add(new int[]{nx, ny});
                    }
                }
            }
        }
        return farthest;
    }

    protected List<int[]> bfs(int[][] map, int startX, int startY, int goalX, int goalY) 
    {
        bfsNodeCount = 0;

        boolean[][] visited = new boolean[size][size];
        Map<String, String> parent = new HashMap<>();
        Queue<int[]> q = new LinkedList<>();
        q.add(new int[]{startX, startY});
        visited[startX][startY] = true;

        while (!q.isEmpty()) 
        {
            int[] curr = q.poll();
            bfsNodeCount++;

            int cx = curr[0], cy = curr[1];
            if (cx == goalX && cy == goalY) 
            {
                List<int[]> path = new ArrayList<>();
                String key = cx + "," + cy;
                while (parent.containsKey(key)) 
                {
                    String[] parts = key.split(",");
                    path.add(0, new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])});
                    key = parent.get(key);
                }
                return path;
            }

            for (int[] n : getNeighbors(cx, cy)) 
            {
                int nx = n[0], ny = n[1];
                if (!visited[nx][ny] && map[nx][ny] != BLOCKED) 
                {
                    visited[nx][ny] = true;
                    q.add(new int[]{nx, ny});
                    parent.put(nx + "," + ny, cx + "," + cy);
                }
            }
        }

        return null; 
    }
}
