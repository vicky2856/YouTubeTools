package com.YouTubeTools.YouTubeTools.controller;


import com.YouTubeTools.YouTubeTools.Service.ThumbnailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ThumbnailController {
    @Autowired
    ThumbnailService service;
    @GetMapping("/thumbnail")
    public String getthumbnail(){
        return "thumbnail";
    }

    @PostMapping("/get-thumbnail")
    public String showThumbnail(@RequestParam(value = "videoUrlOrId", required = false) String videoUrlOrId, Model model) {
        String trimmedUrl = videoUrlOrId == null ? "" : videoUrlOrId.trim();
        System.out.println("Received = " + trimmedUrl);

        if (trimmedUrl.isEmpty()) {
            model.addAttribute("error", "Please enter a YouTube video URL or ID.");
            return "thumbnail";
        }

        String videoId = service.extractVideoID(trimmedUrl);
        if (videoId == null) {
            model.addAttribute("error", "Invalid YouTube URL");
            return "thumbnail";
        }

        String thumbnailUrl = "https://img.youtube.com/vi/" + videoId + "/maxresdefault.jpg";
        model.addAttribute("thumbnailUrl", thumbnailUrl);
        model.addAttribute("videoId", videoId);
        return "thumbnail";
    }

}
