package service;

import java.util.List;

import model.DataRecord;
import repository.DataRepository;

public class InsertService {

	public InsertService() {}

	
	/**
     * 데이터를 DB에 배치 삽입합니다.
     * @param tableName 데이터를 삽입할 테이블 이름 (Logger Code)
     * @param list 삽입할 DataRecord 목록
     */
	public void save(String tableName, List<DataRecord> list) {
	    DataRepository repo = new DataRepository(tableName);
	    repo.batchInsert(list);
	}
    
}
