public class Main 
{
    public static void main(String[] args) 
    {
        int size = 10;
        double p = 0.3;

        for (int i = 0; i < 5; i++) // changes 5 to however many ships you want
        { 
            ShipMap map = new ShipMap(size, p);
            System.out.println("Generated Ship #" + i + ":");
            map.printShip();

            int[][] grid = map.getGrid();
            ExpectedMovesCalculator calc = new ExpectedMovesCalculator(grid);
            calc.computeExpectedMoves();
            calc.exportToCSV("T_ship" + i + ".csv");

            double[][][][] T = calc.getT();
            double maxVal = -1;
            int[] bestBot = new int[2];
            int[] bestRat = new int[2];

            for (int bx = 0; bx < size; bx++) 
            {
                for (int by = 0; by < size; by++) 
                {
                    for (int rx = 0; rx < size; rx++) 
                    {
                        for (int ry = 0; ry < size; ry++) 
                        {
                            if (T[bx][by][rx][ry] > maxVal && T[bx][by][rx][ry] < 2000) 
                            {
                                maxVal = T[bx][by][rx][ry];
                                bestBot = new int[]{bx, by};
                                bestRat = new int[]{rx, ry};
                            }
                        }
                    }
                }
            }

            System.out.printf("Most difficult config (Ship %d): Bot(%d,%d), Rat(%d,%d) => T = %.2f\n",
                    i, bestBot[0], bestBot[1], bestRat[0], bestRat[1], maxVal);
            System.out.println("----------------------------------------");
        }
    }
}
