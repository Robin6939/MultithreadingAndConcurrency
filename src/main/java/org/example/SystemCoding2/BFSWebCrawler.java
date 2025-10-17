package org.example.SystemCoding2;

import java.util.*;

public class BFSWebCrawler {
    int maxDepth;
    int maxPages;
    String host;
    Queue<Runnable> taskQueue;
    int numWorkers;
    boolean isShutdown = false;
    private final List<Thread> threads = new ArrayList<>();
    Queue<Endpoint> bfs = new LinkedList<>();

    public static class Endpoint {
        String url;
        int depth;
        Endpoint(String url, int depth) {
            this.url = url;
            this.depth = depth;
        }
    }

    BFSWebCrawler(String host, int maxDepth, int maxPages, int numWorkers) {
        this.host = host;
        this.maxPages = maxPages;
        this.maxDepth = maxDepth;
        this.numWorkers = numWorkers;
        this.taskQueue = new LinkedList<>();
        for(int i=0;i<numWorkers;i++) {
            final int finalI = i;
            Thread thread = new Thread(() -> {
                synchronized (this) {
                    while(true) {
                        int x = 0;
                        while(taskQueue.isEmpty()) {
                            try {
                                wait();
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                            if(isShutdown) {
                                x=1;
                                break;
                            }
                        }
                        if(taskQueue.isEmpty()==false) {
                            taskQueue.poll().run();
                            System.out.println("thread"+finalI);
                        }
                        if(isShutdown)
                            break;
                    }
                }
            }, "Thead Number: " + finalI);
            thread.start();
            threads.add(thread);
        }
    }

    void shutdown() {
        synchronized (this) {
            isShutdown = true;
            notifyAll();
        }
        for (Thread thread : threads) {
            try { thread.join(); } catch (Exception ignored) {}
        }
        System.out.println("Program ended gracefully");
    }

    void submit(Runnable runnable) {
        synchronized (this) {
            if(isShutdown) {
                System.out.println("No more tasks being accepted now");
                return;
            }
            taskQueue.add(runnable);
            notifyAll();
        }
    }

    void crawl() {
        Endpoint hostEndpoint = new Endpoint(host, maxDepth);
        bfs.add(hostEndpoint);
        for(int i=0;i<numWorkers;i++) {
            submit(new Runnable() {
                @Override
                public void run() {
                    bfsQueue();
                }
            });
        }
        shutdown();
    }



    void bfsQueue() {
        Endpoint endpoint;
        synchronized (this) {
            if(bfs.isEmpty()) {
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            if(bfs.isEmpty())
                return;
            endpoint = bfs.poll();
        }
        System.out.println(endpoint.url + " is being crawled by thread: "+ Thread.currentThread().getName());
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println(endpoint.url + " has been crawled by thread: "+ Thread.currentThread().getName());
        List<String> childUrls = HtmlParser.getUrls(endpoint.url);
        if(endpoint.depth == 1)
            return;
        synchronized (this) {
            for(String url:childUrls) {
                bfs.add(new Endpoint(url, endpoint.depth-1));
            }
        }
    }

    // -------------------------
    // Mock HtmlParser for testing
    // -------------------------
    public static class HtmlParser {
        private static final Map<String, List<String>> urlGraph = new HashMap<>();
        static {
            urlGraph.put("A", Arrays.asList("B", "C"));
            urlGraph.put("B", Arrays.asList("D", "E"));
            urlGraph.put("C", Arrays.asList("F"));
            urlGraph.put("D", Collections.emptyList());
            urlGraph.put("E", Arrays.asList("G"));
            urlGraph.put("F", Collections.emptyList());
            urlGraph.put("G", Collections.emptyList());
        }

        public static List<String> getUrls(String url) {
            return urlGraph.getOrDefault(url, Collections.emptyList());
        }
    }

    // -------------------------
    // Main function to test
    // -------------------------
    public static void main(String[] args) {
        BFSWebCrawler crawler = new BFSWebCrawler("A", 10, 5, 10);
        crawler.crawl();
    }
}
