package org.example.devfolio.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller to handle static resource routing for SPA.
 * Ensures index.html is served for the root path.
 */
@Controller
public class WebController {

    /**
     * Handle root path - forward to index.html for SPA
     */
    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }

}
