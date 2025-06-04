package com.smoothresources.smoothdowndetector.velocity.log;

import java.util.logging.Logger;

public class WrappedLogger extends Logger {

    private final org.slf4j.Logger velocityLogger;

    public WrappedLogger(org.slf4j.Logger velocityLogger) {
        super(velocityLogger.getName(), null);
        this.velocityLogger = velocityLogger;
    }

    @Override
    public void info(String msg) {
        velocityLogger.info(msg);
    }

    @Override
    public void warning(String msg) {
        velocityLogger.warn(msg);
    }

    @Override
    public void severe(String msg) {
        velocityLogger.error(msg);
    }
}
