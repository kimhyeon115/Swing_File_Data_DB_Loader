package service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class LogService {
	
	private final String ERROR_LOG_DIR = "common/log";
	
	private JTextArea logArea;
	
	public LogService(JTextArea logArea) {
		this.logArea = logArea;
		try {
            Files.createDirectories(Paths.get(ERROR_LOG_DIR));
        } catch (IOException e) {
            System.err.println("경고: 에러 로그 디렉토리 생성 실패: " + ERROR_LOG_DIR);
        }
	}
	
	
	public void log(String first, String second, String third, boolean error) {
		
        List<String> values = new ArrayList<>();
        
        if (first != null) {
            values.add(first);
        }
        if (second != null) {
            values.add(second);
        }
        if (third != null) {
            values.add(third);
        }

        String logMessage = "";
        int count = values.size();

        if (count == 1) {
            logMessage = values.get(0);
        } else if (count == 2) {
            logMessage = String.format("%s\t%s", values.get(0), values.get(1));
        } else if (count >= 3) {
            logMessage = String.format("%s\t%s\t\t%s", values.get(0), values.get(1), values.get(2));
        }
        final String finalLogMessage = logMessage + "\n";
        
        SwingUtilities.invokeLater(() -> {
        	logArea.append(finalLogMessage);
        	logArea.setCaretPosition(logArea.getDocument().getLength());
        });
        
        if (error) {
        	writeErrorToFile(finalLogMessage);
        }
	}
	
	
	public void writeErrorToFile(String messageContent) {
		try {
            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String logFileName = date + "_error.log";
            
            Path logFilePath = Paths.get(ERROR_LOG_DIR, logFileName);
            
            String fullLogLine = messageContent;
            
            Files.write(
                logFilePath, 
                fullLogLine.getBytes("UTF-8"), 
                StandardOpenOption.CREATE, 
                StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("치명적 에러: 에러 로그 파일 쓰기 실패: " + e.getMessage());
        }
	}
	
	
	public void clearLog() {
        SwingUtilities.invokeLater(() -> {
            logArea.setText("");
        });
    }

}
