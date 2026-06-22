package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import config.DBConfig;
import model.Logger;
import model.Sensor;

public class LoggerRepository {

	private static final String Q_LOGGER =
            "SELECT ID, LGCODE, FILE_PATH FROM logger ORDER BY LGCODE";

    private static final String Q_SENSOR =
            "SELECT ID, LOGGER_ID, NM_DIST_OBSV, SEN_ORDER FROM sensor WHERE LOGGER_ID=? ORDER BY SEN_ORDER";

    
    public List<Logger> findLoggers() {
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(Q_LOGGER);
             ResultSet rs = ps.executeQuery()) {

            List<Logger> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Logger(
                    rs.getInt("ID"),
                    rs.getString("LGCODE"),
                    rs.getString("FILE_PATH")
                ));
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }

    
    public List<Sensor> findSensors(int loggerId) {
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(Q_SENSOR)) {

            ps.setInt(1, loggerId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Sensor> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Sensor(
                        rs.getInt("ID"),
                        rs.getInt("LOGGER_ID"),
                        rs.getString("NM_DIST_OBSV"),
                        rs.getInt("SEN_ORDER")
                    ));
                }
                return list;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }
    
    
    /**
     * 데이터베이스 연결을 시도하고 성공 여부를 반환합니다.
     * @return 연결 성공 시 true, 실패 시 false
     */
    public boolean testConnection() {
    	
    	DataSource ds = DBConfig.getDataSource();
    	
    	if (ds == null) {
    		return false;
    	}
    	
        try (Connection conn = ds.getConnection()) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
}
