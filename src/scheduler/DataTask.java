package scheduler;

import java.util.List;

import model.DataRecord;
import model.Logger;
import model.Sensor;
import repository.LoggerRepository;
import service.FileService;
import service.InsertService;
import service.LogRotationService;
import service.LogService;
import service.ParseService;
import util.DateTimeUtil;

public class DataTask implements Runnable {
	
	private final LogService logService;
	private final FileService fileService;
	private final ParseService parseService;
	private final LogRotationService rotationService;
	private final LoggerRepository loggerRepository;
	private final InsertService insertService;
	
	public DataTask(LogService logService, 
			FileService fileService, 
			ParseService parseService, 
			LogRotationService rotationService, 
			LoggerRepository loggerRepository,
			InsertService insertService) 
	{
		this.logService = logService;
		this.fileService = fileService;
		this.parseService = parseService;
		this.rotationService = rotationService;
        this.loggerRepository = loggerRepository;
        this.insertService = insertService;
		
		fileService.setLog(logService);
	}
	

	@Override
	public void run() {
		logService.log("---- 업로드 시작 ----", null, null, false);
		
		try {
            List<Logger> loggers = loggerRepository.findLoggers();
            
            if (loggers.isEmpty()) {
                logService.log(DateTimeUtil.getFormattedCurrentTime(), "조회된 Logger(로거) 정보가 없습니다.", null, false);
                logService.log("---- 업로드 종료 ----\n", null, null, false);
                return;
            }
            
            for (Logger logger : loggers) {
            	
            	List<Sensor> sensors = loggerRepository.findSensors(logger.getId());
        		
        		if (sensors.isEmpty()) {
        			logService.log(DateTimeUtil.getFormattedCurrentTime(), logger.getCode(), "조회된 Sensor(센서) 정보가 없습니다", false);
        			logService.log("---- 업로드 종료 ----\n", null, null, false);
        			return;
        		}
            	
                List<String> lines = fileService.readNewRecords(logger);
                
                if (lines == null) {
                	rotationService.rotateFile(logger, fileService);
                	continue;
                }
                
                if (lines.isEmpty()) {
                	logService.log(DateTimeUtil.getFormattedCurrentTime(), logger.getCode(), "새로운 데이터 없음", false);
                } else {
                    List<DataRecord> records = parseService.parse(logger, lines, sensors);
                    
                    if (records != null) {
                    	uploadToDatabase(records, logger);
                    	logService.log(DateTimeUtil.getFormattedCurrentTime(), logger.getCode(), "데이터 업로드 성공", false);
                    }
                }

                rotationService.rotateFile(logger, fileService);
            }
			
		} catch (Exception e) {
			logService.log(DateTimeUtil.getFormattedCurrentTime(), "데이터 업로드 실패", e.getMessage(), true);
            e.printStackTrace();
		}
		logService.log("---- 업로드 종료 ----\n", null, null, false);
	}
	
	
	private void uploadToDatabase(List<DataRecord> records, Logger logger) {
        String tableName = logger.getCode(); 
        this.insertService.save(tableName, records);
    }
    
}
