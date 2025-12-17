package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import config.DBConfig;
import model.DataRecord;

public class DataRepository {

	private String SQL = "";
	
	public DataRepository(String tableName) {
		this.SQL = "INSERT IGNORE INTO " + tableName + " (SEN_ID, DTTM, RAW_VAL) VALUES (?, ?, ?)";
	}
       
	
    public void batchInsert(List<DataRecord> list) {
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {

            for (DataRecord r : list) {
                ps.setInt(1, r.getSensorId());
                ps.setTimestamp(2, r.getDataTime());
                ps.setDouble(3, r.getRawVal());
                ps.addBatch();
            }
            ps.executeBatch();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}
