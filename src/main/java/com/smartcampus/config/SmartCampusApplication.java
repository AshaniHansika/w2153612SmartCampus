package com.smartcampus.config;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

import com.smartcampus.resource.DiscoveryResource;
import com.smartcampus.resource.RoomResource;

@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
    
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        // Register the Resources manually to ensure they are picked up by Tomcat
        classes.add(DiscoveryResource.class);
        classes.add(RoomResource.class);
        return classes;
    }
}
