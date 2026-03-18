package ru.ksa.sortphoto.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.ksa.sortphoto.service.SortService;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/")
public class SortController {

    private SortService sortService;

    public SortController(SortService sortService) {
        this.sortService = sortService;
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("server is working");
    }

    @GetMapping("/start")
    public ResponseEntity<String> showStartPage() throws Exception{
        ClassPathResource resource = new ClassPathResource("static/start.html");
        String html = StreamUtils.copyToString(resource.getInputStream(),
                StandardCharsets.UTF_8);


        return ResponseEntity
                .ok()
                .header("Content-Type", "text/html; charset=UTF-8")
                .body(html);
    }

    @PostMapping("/process")
    public ResponseEntity<String> processPhotos(@RequestParam("photoPath") String photoPath){

        sortService.processAllPhotos(photoPath);

        return ResponseEntity
                .ok()
                .header("Content-Type", "text/html; charset=UTF-8")
                .body("""
                       <h2>Обработка завершена!</h2>
                       <p>Путь к папке: ""\" + photoPath + ""\"</p>
                       <a href="/start">Вернуться к форме</a>
                       """);
    }


}
