package service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import model.Logger;
import util.DateTimeUtil;

public class FileService {
	
	private LogService log;
	private final OffsetManager offsetManager;
	
	public FileService(OffsetManager offsetManager) {
 		this.offsetManager = offsetManager;
	}
	
	public void setLog(LogService log) {
		this.log = log;
	}
	
	
	/**
 	 * 새로운 데이터를 오프셋부터 읽어와 DB에 업로드 후 오프셋을 업데이트합니다.
 	 * @param logger 처리할 파일 정보
 	 * @return 새로 읽어온 데이터 레코드 리스트 (Raw String Lines)
 	 */
	public List<String> readNewRecords(Logger logger) {
		
		long lastOffset = offsetManager.loadOffset(logger);
		File file = new File(logger.getPath());
		
		if (!file.exists()) {
			return null;
		}
		
		List<String> newLines = new ArrayList<>();
		
		try (FileInputStream fis = new FileInputStream(file);
				InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
				BufferedReader br = new BufferedReader(isr)) {
			
			long fileSize = file.length();
			
			if (fileSize < lastOffset) {
                lastOffset = 0;
            }
			
			fis.getChannel().position(lastOffset);
			
			String line;
			while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    newLines.add(line);
                }
            }

			long newOffset = fis.getChannel().position();
            if (newOffset != lastOffset) {
                offsetManager.saveOffset(logger, newOffset);
            }
			
		} catch (Exception e) {
			if (log != null) {
                log.log(DateTimeUtil.getFormattedCurrentTime(), "파일 읽기 중 치명적 오류 발생", logger.getPath(), true);
            }
			return null;
		}
		
		return newLines;
	}
	
	/**
	 * 파일 회전 서비스에서 오프셋을 리셋하기 위해 사용
	 */
	public void resetOffset(Logger logger, long offset) {
		offsetManager.saveOffset(logger, offset); 
	}

}
