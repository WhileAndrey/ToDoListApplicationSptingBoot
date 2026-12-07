package ru.kiselev.entity.dto;

import ru.kiselev.entity.Record;

import java.util.List;

public class RecordsContainerDto {
    private final String username;
    private final List<Record> records;
    private final int numberOfDoneRecords;
    private final int numberOfActiveRecords;

    public RecordsContainerDto(String username, List<Record> records, int numberOfDoneRecords, int numberOfActiveRecords) {
        this.username = username;
        this.records = records;
        this.numberOfDoneRecords = numberOfDoneRecords;
        this.numberOfActiveRecords = numberOfActiveRecords;
    }

    public String getUsername() {
        return username;
    }

    public List<Record> getRecords() {
        return records;
    }

    public int getNumberOfDoneRecords() {
        return numberOfDoneRecords;
    }

    public int getNumberOfActiveRecords() {
        return numberOfActiveRecords;
    }
}
