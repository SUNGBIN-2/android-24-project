package com.example.obd_view;

import java.util.HashSet;
import java.util.Set;

public class SpeedData {

    private static SpeedData instance;
    private int speed = 0;

    public interface SpeedListener {
        void onSpeedChanged(int speed);
    }

    private final Set<SpeedListener> listeners = new HashSet<>();

    public static SpeedData getInstance() {
        if (instance == null) instance = new SpeedData();
        return instance;
    }

    public void addListener(SpeedListener listener) {
        listeners.add(listener);
        listener.onSpeedChanged(speed); // 처음 진입 시 현재 속도 전달
    }

    public void removeListener(SpeedListener listener) {
        listeners.remove(listener);
    }

    /** ⭐ 1페이지 → 2페이지로 속도 전달 */
    public void updateSpeed(int newSpeed) {
        speed = newSpeed;

        for (SpeedListener l : listeners) {
            l.onSpeedChanged(speed);
        }
    }

    public int getSpeed() {
        return speed;
    }
}
