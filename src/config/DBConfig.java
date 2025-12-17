package config;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DBConfig {
	
	private static volatile HikariDataSource dataSource;
	
	public static DataSource getDataSource() {
		if (dataSource == null) {
			synchronized (DBConfig.class) {
				if (dataSource == null) {
					HikariConfig config = new HikariConfig();
					config.setDriverClassName("org.mariadb.jdbc.Driver");
					config.setJdbcUrl("jdbc:mariadb://localhost:3306/jeungpyeong");
					config.setUsername("jeungpyeong");
					config.setPassword("dain1234!@#$");
					config.setMaximumPoolSize(10);
					config.setConnectionTimeout(5000);
			        
			        config.setInitializationFailTimeout(-1);
			        
			        try {
			        	dataSource = new HikariDataSource(config);
			        } catch (Exception e) {
			        	return null;
			        }
				}
			}
		}
		
		return dataSource;
	}

}
