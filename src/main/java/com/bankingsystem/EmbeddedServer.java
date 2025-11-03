package com.bankingsystem;

import java.io.File;
import java.net.MalformedURLException;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import com.bankingsystem.util.DatabaseInitializer;


public class EmbeddedServer {
    
    private static final int PORT = 8080;
    private static final String CONTEXT_PATH = "/banking-system";
    
    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("Banking Management System");
        System.out.println("Starting Embedded Tomcat Server...");
        System.out.println("============================================");
        
       
        System.out.println("\nInitializing database...");
        DatabaseInitializer.initialize();
        DatabaseInitializer.displayInitInfo();
        
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(PORT);
        tomcat.getConnector(); 
        
        try {
           
            String webappDirLocation = "src/main/webapp/";
            Context context = tomcat.addWebapp(CONTEXT_PATH, new File(webappDirLocation).getAbsolutePath());
            

            try {
                context.setConfigFile(new File("src/main/webapp/WEB-INF/web.xml").toURI().toURL());
            } catch (MalformedURLException e) {
                System.err.println("Warning: Could not set web.xml config file");
            }
            
            File additionWebInfClasses = new File("target/classes");
            WebResourceRoot resources = new StandardRoot(context);
            resources.addPreResources(
                new DirResourceSet(resources, "/WEB-INF/classes", 
                    additionWebInfClasses.getAbsolutePath(), "/"));
            context.setResources(resources);
            
           
            context.setParentClassLoader(Thread.currentThread().getContextClassLoader());
            
            System.out.println("\nStarting server on port " + PORT + "...");
            tomcat.start();
            
            System.out.println("\n============================================");
            System.out.println("Server started successfully!");
            System.out.println("============================================");
            System.out.println("\nAccess the application at:");
            System.out.println("http://localhost:" + PORT + CONTEXT_PATH);
            System.out.println("\nPress Ctrl+C to stop the server");
            System.out.println("============================================\n");
            
            tomcat.getServer().await();
            
        } catch (LifecycleException e) {
            System.err.println("Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
