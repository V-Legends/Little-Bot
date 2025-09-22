import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

public class ExpectedMovesCalculator 
{
    private int[][] grid;
    private int size;
    private double[][][][] T;

    public ExpectedMovesCalculator(int[][] grid) 
    {
        this.grid = grid;
        this.size = grid.length;
        this.T = new double[size][size][size][size];
        for (double[][][] bx : T)
            for (double[][] by : bx)
                for (double[] rx : by)
                    Arrays.fill(rx, 2000); 
    }

    public void computeExpectedMoves() 
    {
        for (int bx = 0; bx < size; bx++) 
        {
            for (int by = 0; by < size; by++) 
            {
                if (grid[bx][by] == 1) continue;

                for (int rx = 0; rx < size; rx++) 
                {
                    for (int ry = 0; ry < size; ry++) 
                    {
                        if (grid[rx][ry] == 1) continue;

                        if (bx == rx && by == ry) 
                        {
                            T[bx][by][rx][ry] = 0;
                        } else {
                            T[bx][by][rx][ry] = simulateExpectedMoves(bx, by, rx, ry);
                        }
                    }
                }
            }
        }
    }

    private double simulateExpectedMoves(int bx, int by, int rx, int ry) 
    {
        return Math.abs(bx - rx) + Math.abs(by - ry); 
    }

    public double[][][][] getT() 
    {
        return T;
    }

    public void exportToCSV(String filename) 
    {
        try (FileWriter writer = new FileWriter(filename)) 
        {
            writer.write("bot_x,bot_y,rat_x,rat_y,T\n");

            for (int bx = 0; bx < size; bx++) 
            {
                for (int by = 0; by < size; by++) 
                {
                    for (int rx = 0; rx < size; rx++) 
                    {
                        for (int ry = 0; ry < size; ry++) 
                        {
                            double val = T[bx][by][rx][ry];
                            if (val >= 0 && val < 2000) 
                            {
                                writer.write(String.format("%d,%d,%d,%d,%.6f\n", bx, by, rx, ry, val));
                            }
                        }
                    }
                }
            }

            System.out.println("Exported T to " + filename);
        } 
        catch (IOException e) 
        {
            System.err.println("Error writing CSV: " + e.getMessage());
        }
    }
}
