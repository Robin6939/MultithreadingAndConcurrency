//package org.example.WebCrawler;
//
//import java.util.*;
//import java.util.concurrent.*;
//
///*
//This is closest to BFS and better concurrency
// */
//
//public class WebCrawlerBFSMultithreading {
//    private final String hostUrl;
//    private final BlockingQueue<String> queue;
//    private final Set<String> visited;
//    private final ExecutorService executor;
//
//    public WebCrawlerBFSMultithreading(String hostUrl) {
//        this.hostUrl = hostUrl;
//        this.queue = new LinkedBlockingQueue<>();
//        this.visited = ConcurrentHashMap.newKeySet();
//        this.executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
//    }
//
//    public void start() throws InterruptedException {
//        queue.add(hostUrl);
//        for (int i = 0; i < Runtime.getRuntime().availableProcessors(); i++) {
//            executor.submit(this::worker);
//        }
//        executor.shutdown();
//        executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
//    }
//
//    private void worker() {
//        try {
//            while (true) {
//                String url = queue.poll(2, TimeUnit.SECONDS);
//                if (url == null) break; // stop if idle for too long
//
//                if (!url.startsWith(hostUrl) || !visited.add(url)) {
//                    continue; // skip if out of domain or already seen
//                }
//
//                System.out.println("Crawling: " + url);
//                Queue<String> links = HtmlParser.getUrls(url);
//                for (String link : links) {
//                    queue.offer(link);
//                }
//            }
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
//    }
//}
