package com.example.obd_view;

import com.google.gson.annotations.SerializedName;

public class ObdRealtimeData {

    @SerializedName("speed_kmh")
    private double speed;

    @SerializedName("rpm")
    private int rpm;

    @SerializedName("coolant_c")
    private int coolantTemp;

    @SerializedName("throttle_pct")
    private double throttlePosition;

    // 👇 [수정 1] 연료량(fuelLevel) 변수의 타입을 int에서 double로 변경
    @SerializedName("fuel_level_pct")
    private double fuelLevel;

    @SerializedName("engine_temp_c")
    private int engineTemp;

    @SerializedName("battery_soc_pct")
    private int batterySoc;

    @SerializedName("odometer_km")
    private int odometer;


    // Getter methods
    public double getSpeed() {
        return speed;
    }

    public int getRpm() {
        return rpm;
    }

    public int getCoolantTemp() {
        return coolantTemp;
    }

    public double getThrottlePosition() {
        return throttlePosition;
    }

    // 👇 [수정 2] Getter의 반환 타입도 double로 변경
    public double getFuelLevel() {
        return fuelLevel;
    }

    public int getEngineTemp() {
        return engineTemp;
    }

    public int getBatterySoc() {
        return batterySoc;
    }

    public int getOdometer() {
        return odometer;
    }
}
