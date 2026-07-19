package com.YouTubeTools.YouTubeTools.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.YouTubeTools.YouTubeTools.Model.VideoDetails;
import com.YouTubeTools.YouTubeTools.Service.ThumbnailService;
import com.YouTubeTools.YouTubeTools.Service.YouTubeService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@Controller
@RequiredArgsConstructor
public class YouTubeVideoController {
    private final YouTubeService youtubeservice;
    private final ThumbnailService service;
    @GetMapping("/youtbue/video-details")
    public String showVideoFrom() {
        return "video-details";
    }

    @PostMapping("/youtube/video-details")
    public String fetchVideoDetails(@RequestParam String videoUrlOrId,Model model) {
        String videoId= service.extractVideoID(videoUrlOrId);
        if(videoId==null){
            model.addAttribute("error","Invalid YouTube URL or ID");
            return "video-details";
        }
        VideoDetails details= youtubeservice.getVideoDetails(videoId);
        if(details==null){
            model.addAttribute("error","Video Not Found");

        }
        else{
            model.addAttribute("videoDetails", details);
        }
        model.addAttribute("videoUrlOrId", videoUrlOrId);
        
        return "video-details";
    }
    
    
}
