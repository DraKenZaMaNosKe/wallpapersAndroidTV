package com.blackhole.glowtv;

import android.content.Context;

/**
 * PlayerStats - Stub for TV version (no game mechanics)
 */
public class PlayerStats {
    private static PlayerStats instance;

    private PlayerStats(Context context) {}

    public static PlayerStats getInstance(Context context) {
        if (instance == null) {
            instance = new PlayerStats(context);
        }
        return instance;
    }

    public void updateCombo() {}
    public int getCurrentCombo() { return 0; }
    public int getTotalScore() { return 0; }
    public void onMeteorLaunched() {}
    public int onImpact(boolean direct) { return 0; }
    public void onSpecialAttack(String type) {}
    public void updatePlanetHealth(int health) {}
}
