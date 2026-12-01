package com.basil.flow.common.log;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

import java.net.InetAddress;

public class IPConverterConfig extends ClassicConverter {

    private String ipAddress;

    @Override
    public void start() {
        try {
            ipAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            ipAddress = "unknown";
        }
        super.start();
    }

    @Override
    public String convert(ILoggingEvent event) {
        return ipAddress;
    }
}
