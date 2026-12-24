package com.mahmutalperenunal.adaptivehz.core.shizuku;

import android.os.IBinder;
import com.mahmutalperenunal.adaptivehz.core.shizuku.IInputEventCallback;

interface IInputMonitorService {
    String listInputDevices() = 1;
    String readRefreshRateSetting(String key) = 2;
    boolean writeRefreshRateSetting(String key, String value) = 3;
    boolean deleteRefreshRateSetting(String key) = 4;
    int readSamsungRefreshRateMode() = 5;
    boolean writeSamsungRefreshRateMode(int value) = 6;
    String inspectSamsungRefreshRateTokenApi() = 7;
    boolean applySamsungRefreshRateTokenLimits(int minRefreshRate, int maxRefreshRate) = 8;
    boolean releaseSamsungRefreshRateTokenLimits() = 9;
    boolean applyHyperOsRefreshRateSetting(String key, int refreshRate) = 10;
    boolean releaseHyperOsRefreshRateSetting() = 11;
    void registerDisplaySessionClient(IBinder client) = 12;
    void startMonitoring(in String[] devicePaths, IInputEventCallback callback) = 13;
    void stopMonitoring() = 14;

    // Shizuku calls this exact code to end the service. With any other one the process stays.
    void destroy() = 16777114;
}
