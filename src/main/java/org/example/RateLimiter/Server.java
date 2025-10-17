package org.example.RateLimiter;

public class Server {
    int timeTakenToProcessEachRequest;
    public Server(int timeTakenToProcessEachRequest) {
        this.timeTakenToProcessEachRequest = timeTakenToProcessEachRequest;
    }
    public void run(RequestParameters requestParameters) {
        System.out.println("Server running...");
        try {
            Thread.sleep(timeTakenToProcessEachRequest);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
