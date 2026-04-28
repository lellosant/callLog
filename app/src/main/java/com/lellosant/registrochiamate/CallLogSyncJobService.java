package com.lellosant.registrochiamate;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.util.Log;

public class CallLogSyncJobService extends JobService {
    private static final String TAG = "CallLogSyncJobService";

    @Override
    public boolean onStartJob(JobParameters params) {
        Log.d(TAG, "Job started to sync call logs");
        
        new Thread(() -> {
            // Sincronizza i registri chiamate nel database
            DatabaseHelper.syncCallLogs(getApplicationContext());
            Log.d(TAG, "Job finished syncing");
            jobFinished(params, false);
        }).start();
        
        return true; // Return true because the work is happening asynchronously
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        Log.d(TAG, "Job stopped before completion");
        return true; // Retry later
    }
}
