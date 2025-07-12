package de.ghost.plotsystem.plot;

public class Plot {

    public static final int SIZE = 32;
    public static final int STREET = 7;
    public static final int TOTAL = SIZE + STREET;

    public static String getPlotId(int x, int z) {
        int plotX = Math.floorDiv(x, TOTAL);
        int plotZ = Math.floorDiv(z, TOTAL);
        return plotX + ";" + plotZ;
    }

    public static int[] getPlotCorner(String plotId) {
        String[] parts = plotId.split(";");
        int x = Integer.parseInt(parts[0]) * TOTAL;
        int z = Integer.parseInt(parts[1]) * TOTAL;
        return new int[]{x, z};
    }

    public static boolean isInsidePlot(int x, int z) {
        int modX = Math.floorMod(x, TOTAL);
        int modZ = Math.floorMod(z, TOTAL);
        return modX < SIZE && modZ < SIZE;
    }

}
