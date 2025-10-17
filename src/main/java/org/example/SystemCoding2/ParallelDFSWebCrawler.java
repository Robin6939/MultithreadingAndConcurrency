package org.example.SystemCoding2;

import java.util.*;

/*
Implement a multi-threaded, DFS-ordered crawler that starts from a URL and returns all in-domain pages up to a
given maxDepth and maxPages. Use a fixed thread pool and ensure clean termination (no hangs, no leaks).
Use only low level concurrency primitives
 */
public class ParallelDFSWebCrawler {
    int maxDepth;
    int maxPages;
    String host;
    int numWorkers = 10;
    java.util.concurrent.ExecutorService executorService = java.util.concurrent.Executors.newFixedThreadPool(10);

    ParallelDFSWebCrawler(int maxDepth, int maxPages, String host) {
        this.maxDepth = maxDepth;
        this.maxPages = maxPages;
        this.host = host;
    }

    void crawl() {
        crawl(host, maxDepth);
        executorService.shutdown();
        try {
            if(executorService.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS)) {
                System.out.println("All threads executed successfully");
            } else {
                System.out.println("Certain threads were terminated to end the program since it exceeded the time limit");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        System.out.println("Program ended gracefully");
    }

    void crawl(String host, int depthLeft) {
        System.out.println(host + " page was crawled");
        synchronized(this) {
            maxPages--;
            if(maxPages==0) {
                System.out.println("Pages bottleneck");
                return;
            }
        }
        if(depthLeft==1) {
            System.out.println("Depth bottleneck");
            return;
        }
        List<Thread> tasks = new ArrayList<>();
        List<String> urls = HtmlParser.getUrls(host);
        for(String url:urls) {
            System.out.println(host + " from depth " + depthLeft + " calling " + url);
            final int depth = depthLeft - 1;
            executorService.submit(() -> {
                tasks.add(Thread.currentThread());
                crawl(url, depth);
            });
        }
        for(Thread task:tasks) {
            try {
                task.join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        System.out.println("Thread crawling page " + host + " is ending");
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
        ParallelDFSWebCrawler crawler = new ParallelDFSWebCrawler(5, 10, "A");
        crawler.crawl();
    }
}
