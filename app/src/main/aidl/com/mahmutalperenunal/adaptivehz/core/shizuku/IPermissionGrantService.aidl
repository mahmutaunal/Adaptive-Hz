package com.mahmutalperenunal.adaptivehz.core.shizuku;

interface IPermissionGrantService {
    // Empty when the command succeeded, otherwise what Android answered.
    String grantWriteSecureSettings() = 1;

    // Shizuku calls this exact code to end the service. With any other one the process stays.
    void destroy() = 16777114;
}
