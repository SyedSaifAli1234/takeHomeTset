package com.releasemanager;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws Exception {
        Database.initialize();

        ReleaseService releaseService = new ReleaseService();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/deploy", new DeployHandler(releaseService));
        server.createContext("/services", new ServicesHandler(releaseService));
        server.start();

        System.out.println("Release Manager running on http://localhost:8080");
    }
}
