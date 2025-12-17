package util;

import java.nio.file.Path;
import java.nio.file.Paths;

import model.Logger;

public class LoggerFileName {
	
	public static String fileNameWithExtension(Logger logger) {
		
		Path source = Paths.get(logger.getPath());
		String filePath = source.getFileName().toString();
        int firstDotIndex = filePath.indexOf(".");
        
        String fileBaseName;
        if (firstDotIndex > 0) {
            fileBaseName = filePath.substring(0, firstDotIndex);
        } else {
            fileBaseName = filePath;
        }
        
        return fileBaseName;
	}

}
