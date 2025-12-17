package model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Sensor {
	private int id;
    private int loggerId;
    private String name;
    private int order;
}
