package service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import model.Logger;
import util.LoggerFileName;

public class OffsetManager {
	
	private static final String BASE_OFFSET_DIR = "common/offset";
	
	public OffsetManager() {
		try {
			Files.createDirectories(Paths.get(BASE_OFFSET_DIR));
		} catch (IOException e) {
			System.err.println("오프셋 기본 디렉토리 생성 실패: " + e.getMessage());
		}
	}
	
	
	private Path getOffsetFilePath(Logger logger) {
		String fileName = LoggerFileName.fileNameWithExtension(logger) + ".offset.txt";
		return Paths.get(BASE_OFFSET_DIR, fileName);
	}
	
	
	/**
     * 오프셋 파일에서 마지막 오프셋 값을 읽어옵니다.
     * @return 저장된 오프셋 값, 없거나 실패하면 0L
     */
	public long loadOffset(Logger logger) {
		Path offsetFilePath = getOffsetFilePath(logger);
		
		if (Files.exists(offsetFilePath)) {
			try {
				String content = Files.readString(offsetFilePath, StandardCharsets.UTF_8).trim();
				if (!content.isEmpty()) {
					return Long.parseLong(content);
				}
			} catch (IOException | NumberFormatException e) {
				return 0L;
			}
		}
		
		return 0L;
	}
	
	
	/**
     * 현재 오프셋 값을 파일에 저장합니다.
     * @param offset 저장할 바이트 오프셋
     */
	public void saveOffset(Logger logger, long offset) {
		Path offsetFilePath = getOffsetFilePath(logger);
		
		try {
			Files.writeString(
				offsetFilePath,
				String.valueOf(offset),
				StandardCharsets.UTF_8,
				StandardOpenOption.CREATE,
				StandardOpenOption.TRUNCATE_EXISTING
			);
		} catch (IOException e) {
			System.err.println("오프셋 파일 저장 실패: " + e.getMessage());
		}
	}

}
