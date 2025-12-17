package scheduler;


import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DataScheduler {
	
	private ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private DataTask task;

    public DataScheduler(DataTask task) {
        this.task = task;
    }

    
    public void start(int interval, String timeUnit) {
    	
    	long intervalSeconds = interval;
    	
    	if ("분".equals(timeUnit)) {
    		intervalSeconds = interval * 60L;
    	}
    	
    	if (executor.isShutdown() || executor.isTerminated()) {
    		executor = Executors.newSingleThreadScheduledExecutor();
    	}
    	
        executor.scheduleAtFixedRate(task, 0, intervalSeconds, TimeUnit.SECONDS);
    }

    
    public void stop() {
        executor.shutdownNow();
    }

}
