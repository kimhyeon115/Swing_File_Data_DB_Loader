package model;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DataRecord {
    private int sensorId;
    private Timestamp dataTime;
    private double rawVal;
}
