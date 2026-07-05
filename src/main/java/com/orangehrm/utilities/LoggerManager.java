package com.orangehrm.utilities;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

public class LoggerManager {
	private static Logger logger;
	
    public static Logger getLogger(Class<?> clazz) {
        // If logger is static and reused, but being called multiple times
        if (logger == null) {
            logger = LogManager.getLogger(clazz);
        }
        return logger;
    }

}
