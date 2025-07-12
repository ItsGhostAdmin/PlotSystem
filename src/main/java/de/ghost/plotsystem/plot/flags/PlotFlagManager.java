package de.ghost.plotsystem.plot.flags;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class PlotFlagManager {

    private final Map<String, Map<String, Boolean>> plotFlags = new HashMap<>();

    public boolean getFlag(String plotId, String flagKey) {
        return plotFlags.getOrDefault(plotId, Collections.emptyMap()).getOrDefault(flagKey, false);
    }

    public void setFlag(String plotId, String flagKey, boolean value) {
        plotFlags.computeIfAbsent(plotId, k -> new HashMap<>()).put(flagKey, value);
    }

    public void toggleFlag(String plotId, String flagKey) {
        boolean current = getFlag(plotId, flagKey);
        setFlag(plotId, flagKey, !current);
    }

    public Set<String> getFlagKeys(String plotId) {
        return plotFlags.getOrDefault(plotId, Collections.emptyMap()).keySet();
    }

    public Map<String, Boolean> getAllFlags(String plotId) {
        return plotFlags.getOrDefault(plotId, Collections.emptyMap());
    }

    public void clearFlags(String plotId) {
        plotFlags.remove(plotId);
    }

}
