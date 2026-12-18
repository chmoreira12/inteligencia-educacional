package com.educationalintelligence;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.bind.annotation.*;
import com.educationalintelligence.model.ModelPort;

@RestController
class RuntimeController {
    record RuntimeMode(String mode, boolean modelAvailable) {}
    private final Environment env;
    private final ObjectProvider<ModelPort> model;
    RuntimeController(Environment env, ObjectProvider<ModelPort> model) {
        this.env = env;
        this.model = model;
    }
    @GetMapping("/api/runtime")
    RuntimeMode runtime() {
        String mode = env.acceptsProfiles(Profiles.of("moodle-pilot")) ? "PILOT"
                : env.acceptsProfiles(Profiles.of("moodle-fixture & !demo")) ? "FIXTURE" : "DEMO";
        return new RuntimeMode(mode, model.getIfAvailable() != null);
    }
}
