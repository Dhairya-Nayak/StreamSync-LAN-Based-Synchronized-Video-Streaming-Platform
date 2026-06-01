package com.example.streaming_platform.service;

import org.springframework.stereotype.Service;

import java.net.InetAddress;

@Service
public class NetworkService {

    public String getHostAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "localhost";
        }
    }
}