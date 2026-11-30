package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    // ─── In-Memory Storage ────────────────────────────────────────
    // ConcurrentHashMap is thread-safe — safe for concurrent requests
    // AtomicLong is thread-safe for ID generation
    // WARNING: All data is lost when the server restarts!
    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developerStore.values());
    }

    @Override
    public Developer getDeveloperById(Long developerId) {
        if (!developerStore.containsKey(developerId)) {
            return new Developer();
        }

        return developerStore.get(developerId);

    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {

        List<Developer> developersWithSkill = new ArrayList<>();

        for(Developer developer : developerStore.values()) {
            if(developer.getSkills().contains(skill)) {
                developersWithSkill.add(developer);
            }
        }
        return developersWithSkill;

    }

    @Override
    public Developer createDeveloper(Developer newDeveloper) {
        newDeveloper.setId(counter.getAndIncrement());
        if(newDeveloper.getId() > 3) {
            newDeveloper.addSkill("React");
            newDeveloper.addSkill("Java");
        }
        newDeveloper.addSkill("JavaScript");
        newDeveloper.addSkill("Python");
        newDeveloper.addSkill("Numpy");
        developerStore.put(newDeveloper.getId(), newDeveloper);


        return newDeveloper;
    }

}
