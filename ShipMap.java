import java.util.*;

public class ShipMap 
{
    public static final int BLOCKED = 0;
    public static final int OPEN = 1;
    private int[][] grid;
    private int size;
    private Random rand = new Random();

    public ShipMap(int size, double p) 
    {
        this.size = size;
        this.grid = new int[size][size];
        generateShip(p);
    }

    private void generateShip(double p) 
    {
        //start w/ cells blocked
        for (int i = 0; i < size; i++)
            Arrays.fill(grid[i], BLOCKED);

        int startX = rand.nextInt(size - 2) + 1;
        int startY = rand.nextInt(size - 2) + 1;
        grid[startX][startY] = OPEN;

        //step 1 carves out the initial maze
        boolean progress = true;
        while (progress) 
        {
            progress = false;
            List<int[]> candidates = new ArrayList<>();

            for (int i = 1; i < size - 1; i++) 
            {
                for (int j = 1; j < size - 1; j++) 
                {
                    if (grid[i][j] == BLOCKED && countOpenNeighbors(i, j) == 1) 
                    {
                        candidates.add(new int[]{i, j});
                    }
                }
            }

            if (!candidates.isEmpty()) 
            {
                int[] chosen = candidates.get(rand.nextInt(candidates.size()));
                grid[chosen[0]][chosen[1]] = OPEN;
                progress = true;
            }
        }

        //step 2 eliminates dead ends based on p
        reduceDeadEnds(p);
    }

    private int countOpenNeighbors(int x, int y) 
    {
        int count = 0;
        for (int[] n : getNeighbors(x, y)) 
        {
            if (grid[n[0]][n[1]] == OPEN) count++;
        }
        return count;
    }

    private List<int[]> getNeighbors(int x, int y) 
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

    private void reduceDeadEnds(double p) 
    {
        List<int[]> deadEnds = getDeadEnds();
        int target = (int) (deadEnds.size() * (1 - p));

        while (deadEnds.size() > target) 
        {
            int[] cell = deadEnds.get(rand.nextInt(deadEnds.size()));
            List<int[]> blockedNeighbors = new ArrayList<>();
            for (int[] n : getNeighbors(cell[0], cell[1])) 
            {
                if (grid[n[0]][n[1]] == BLOCKED)
                    blockedNeighbors.add(n);
            }

            if (!blockedNeighbors.isEmpty()) 
            {
                int[] toOpen = blockedNeighbors.get(rand.nextInt(blockedNeighbors.size()));
                grid[toOpen[0]][toOpen[1]] = OPEN;
            }

            deadEnds = getDeadEnds(); 
        }
    }

    private List<int[]> getDeadEnds() 
    {
        List<int[]> result = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) 
            {
                if (grid[i][j] == OPEN && countOpenNeighbors(i, j) == 1) 
                {
                    result.add(new int[]{i, j});
                }
            }
        }
        return result;
    }

    public void printShip() 
    {
        for (int[] row : grid) 
        {
            for (int cell : row) 
            {
                System.out.print(cell == OPEN ? "." : "#");
            }
            System.out.println();
        }
    }
    
    public int[] getRandomOpenCell() {
        Random rand = new Random();
        while (true) {
            int x = rand.nextInt(grid.length);
            int y = rand.nextInt(grid[0].length);
            if (grid[x][y] == 1) { // 1 means OPEN
                return new int[]{x, y};
            }
        }
    }
    

    public int[][] getGrid() 
    {
        return grid;
    }
}
