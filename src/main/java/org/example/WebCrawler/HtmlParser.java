package org.example.WebCrawler;

import java.util.ArrayList;
import java.util.List;

public class HtmlParser {
    public static List<String> getUrls(String url) {
        List<String> toReturn = new ArrayList<>();
        toReturn.add(url+"/1");
        toReturn.add(url+"/2");
        toReturn.add(url+"/3");
        toReturn.add(url+"/4");
        toReturn.add(url+"/5");
        return toReturn;
    }
}
