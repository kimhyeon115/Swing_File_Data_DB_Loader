package model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Logger {
	private int id;
	private String code;
	private String path;
}
