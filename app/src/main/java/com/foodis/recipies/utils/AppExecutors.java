package com.foodis.recipies.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AppExecutors {   // central place for running work off the main thread it has two halves diskIO is a single threaded executor for all room writes and also the one synchronous room read we have and mainThread posts a runnable back to the ui thread the single thread for disk io is deliberate cuz writes happen in submission order with no races its also a singleton via double checked locking so we dont spawn a new thread every time a fragment is created

    private static volatile AppExecutors instance;

    private final ExecutorService diskIO;
    private final Handler mainThreadHandler;

    private AppExecutors() {
        this.diskIO = Executors.newSingleThreadExecutor();// single worker thread for disk io tasks run in the order they were submitted
        this.mainThreadHandler = new Handler(Looper.getMainLooper());// Looper getMainLooper always points at the ui thread
    }

    public static AppExecutors getInstance() {   // double checked locking construction only happens on first call and its safe if two threads try to initialize at the exact same moment
        if (instance == null) {
            synchronized (AppExecutors.class) {
                if (instance == null) {
                    instance = new AppExecutors();
                }
            }
        }
        return instance;
    }

    public ExecutorService diskIO() {
        return diskIO;
    }// the executor the repository submits room work to tasks passed to execute run on a background thread

    public void mainThread(Runnable runnable) {   // post a runnable back to the ui thread use this when a background db query needs to deliver its result to a fragment or viewmodel
        mainThreadHandler.post(runnable);
    }
}
