package com.YouTubeTools.YouTubeTools.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.YouTubeTools.YouTubeTools.Model.Video;
import com.YouTubeTools.YouTubeTools.Model.VideoDetails;
import com.YouTubeTools.YouTubeTools.Model.searchVideo;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;

@Service
@RequiredArgsConstructor
public class YouTubeService {
    private final WebClient.Builder webClientBuilder;

    @Value("${youtube.api.key}")
    private String ApiKey; 
    
    @Value("${youtube.api.base.url}")
    private String baseUrl;


    @Value("${youtube.api.max.related.videos}")    
    private int maxRelatedVideos;  

    public searchVideo searchvideo(String videoTitle){
        List<String> videoIds=searchforvideoId(videoTitle);
        if(videoIds.isEmpty()){
            return searchVideo.builder()
                    .primaryVideo(null)
                    .relatedVideos(Collections.emptyList())
                    .build();
        }
        String primaryVideoId= videoIds.get(0);
        List<String> relatedVideoIds=videoIds.subList(1,Math.min(videoIds.size(),maxRelatedVideos));
        
        Video primaryVideo=getVideoById(primaryVideoId);

        List<Video> relatedVideos= new ArrayList<>();

        for(String id: relatedVideoIds){
            Video video= getVideoById(id);
            if(video!=null){
                relatedVideos.add(video);
            }
        }
        return searchVideo.builder()
            .primaryVideo(primaryVideo)
            .relatedVideos(relatedVideos).
            build();
    }

    public VideoDetails getVideoDetails(String videoId){
        VideoApiResponse response= webClientBuilder.baseUrl(baseUrl).build()
        .get()
        .uri(uriBuilder-> uriBuilder
            .path("/videos")
            .queryParam("part", "snippet")
            .queryParam("id", videoId)
            .queryParam("key",ApiKey)
            .build())
        .retrieve()
        .bodyToMono(VideoApiResponse.class)
        .block();
        if(response==null || response.items.isEmpty()){
            return null;
        }

        Snippet snippet=response.items.get(0).snippet;
        String thumbnailUrl= snippet.thumbnails.getBestThumbnailUrl();
        return VideoDetails.builder()
        .id(videoId)
        .title(snippet.title)
        .description(snippet.description)
        .tags(snippet.tags==null ? Collections.emptyList() : snippet.getTags())
        .thumbnailUrl(thumbnailUrl)
        .channelTitle(snippet.channelTitle)
        .publishedAt(snippet.publishedAt)
        .build();
    }
        
    private List<String> searchforvideoId(String videoTitle){
        SearchApiResponse response= webClientBuilder.baseUrl(baseUrl).build()
        .get()
        .uri(uriBuilder -> uriBuilder
            .path("/search")
            .queryParam("part","snippet")
            .queryParam("q", videoTitle)
            .queryParam("type", "video")
            .queryParam("maxResults",maxRelatedVideos )
            .queryParam("key", ApiKey)
            .build())
            .retrieve()
            .bodyToMono(SearchApiResponse.class)
            .block();

    if(response==null || response.items==null ){
        return Collections.emptyList();    
    }    

    List<String> videoIds=new ArrayList<>();

    for(SearchItem item: response.items){
        videoIds.add(item.id.videoId);
    }
    return videoIds;


    }
    private Video getVideoById(String videoId){
            VideoApiResponse response= (VideoApiResponse) webClientBuilder.baseUrl(baseUrl).build()
                                        .get()
                                        .uri(uriBUilder ->uriBUilder
                                            .path("/videos")
                                            .queryParam("part","snippet")
                                            .queryParam("id", videoId)
                                            .queryParam("key", ApiKey)
                                            .build())
                                            .retrieve()
                                            .bodyToMono(VideoApiResponse.class)
                                            .block();
                        if(response==null || response.items==null){
                            return null;
                        }
                Snippet snippet=response.items.get(0).snippet;
                return Video.builder()
                    .id(videoId)
                    .channelTitle(snippet.channelTitle)
                    .title(snippet.title)
                    .tags(snippet.tags==null ? Collections.emptyList():snippet.tags)
                    .build();                            
                }



    @Data
    static class SearchApiResponse{
        List<SearchItem> items;
    }

    @Data
    static class SearchItem{
        Id id;
    }

    @Data
    static class Id{
        String videoId;
    }

    @Data
    static class VideoApiResponse{
        List<VideoItem> items;
    }

    @Data
    static class VideoItem{
        private Snippet snippet;
    }

    @Data 
    static class Snippet{
        private String title;
        private String description;
        private String channelTitle;
        String publishedAt;
        List<String> tags;
        Thumbnails thumbnails;
    }

    @Data
    static class Thumbnails{
        Thumbnail maxres;
        Thumbnail high;
        Thumbnail medium;
        Thumbnail _defaults;

        String getBestThumbnailUrl(){
            if(maxres !=null) return maxres.url;
            if(high!=null) return high.url;
            if(medium!=null ) return medium.url;
            return _defaults !=null ? _defaults.url : "";
        }
    } 

    @Data 
    static class Thumbnail{
        String url;
    }
}
 