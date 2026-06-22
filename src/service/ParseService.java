package service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.DataRecord;
import model.Logger;
import model.Sensor;
import util.DateTimeUtil;

public class ParseService {
	
	private final LogService logService;
	
	public ParseService(LogService logService) {
		this.logService = logService;
	}

	
	public List<DataRecord> parse(Logger lg, List<String> lines, List<Sensor> sensors) {
		if (lines == null || lines.isEmpty() || sensors == null || sensors.isEmpty()) {
			return java.util.Collections.emptyList();
		}
        List<DataRecord> list = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            String[] arr = line.split(",");
            
            Timestamp dataTimeTs = null;
            String dataTimeStr = null;
            
            if (arr.length < 1) {
            	continue;
            }
            
            dataTimeStr = arr[0].trim();
            dataTimeTs = DateTimeUtil.parseDynamicTimestamp(dataTimeStr);
            
            if (dataTimeTs == null) {
            	logService.log("알림: 유효하지 않은 날짜 포맷 스킵.", lg.getCode(), dataTimeStr, true);
        		continue;
            }

            for (Sensor sensor : sensors) {
            	int sensorId = sensor.getId();
            	
            	int valueIndex = sensor.getOrder() + 1;
            	if (valueIndex >= arr.length) {
            		logService.log("알림: 데이터와 센서 수량이 불일치 스킵.", lg.getCode(), dataTimeStr,  true);
            		break;
            	}
            	
            	String rawValStr = arr[valueIndex].trim();
            	double rawVal = 0.0;
            	
            	try {
            		rawVal = Double.parseDouble(rawValStr);
            	} catch (NumberFormatException e) {
            		rawVal = 0.0;
            	}
            	
            	list.add(new DataRecord(sensorId, dataTimeTs, rawVal));
            }
        }

        return list;
    }
	
}
