package service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import model.Logger;
import util.LoggerFileName;

public class LogRotationService {
	
	/**
	 *  파일 백업으로 rotate 기준
	 *  파일 크기 Byte 단위 설정 값
	 */
	private static final long MAX_FILE_SIZE_BYTES = 1 * 100 * 1024;

	
	/**
     * 파일 크기를 검사하고, 초과하면 파일을 백업본으로 교체합니다.
     * @param fileService Tailing 로직 객체 (오프셋 리셋 필요)
     * @return 회전 성공 여부
     */
    public boolean rotateFile(Logger logger, FileService fileService) {
    	
    	Path source = Paths.get(logger.getPath());
        
        try {
            if (!Files.exists(source)) {
                return false;
            }
            
            long size = Files.size(source);
            
            if (size < MAX_FILE_SIZE_BYTES) {
                return false;
            }
            
            String backupFolderName = LoggerFileName.fileNameWithExtension(logger);
            
            Path directory = source.getParent();
            Path backupDir = directory.resolve(backupFolderName);
            
            try {
                Files.createDirectories(backupDir);
            } catch (IOException e) {
                return false; 
            }
            
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String newBackupFileName = backupFolderName + "_" + timestamp + ".back";
            
            Path target = backupDir.resolve(newBackupFileName);
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);	
        	Files.createFile(source);
        	
        	fileService.resetOffset(logger, 0);

            return true;
            
        } catch (Exception e) {
            return false;
        }
    }
	
}
