package ru.kiselev.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.kiselev.entity.User;
import ru.kiselev.repository.RecordRepository;
import ru.kiselev.entity.Record;
import ru.kiselev.entity.RecordStatus;
import ru.kiselev.entity.dto.RecordsContainerDto;

import jakarta.transaction.Transactional;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecordService {
    private final RecordRepository recordRepository;
    private final UserService userService;

    @Autowired
    public RecordService(RecordRepository recordRepository, UserService userService) {
        this.recordRepository = recordRepository;
        this.userService = userService;
    }

    @Transactional
    public RecordsContainerDto findAllRecords(String filterMode){
        User currentUser = userService.getCurrentUser();

       List<Record> records = currentUser.getRecords().stream()
               .sorted(Comparator.comparingInt(Record::getId))
               .collect(Collectors.toList());

        int numberOfDoneRecords = (int) records.stream().filter(record -> record.getStatus() == RecordStatus.DONE).count();
        int numberOfActiveRecords = (int) records.stream().filter(record -> record.getStatus() == RecordStatus.ACTIVE).count();

        if(filterMode != null && !filterMode.isBlank()){
            String filterModeInUpperCase = filterMode.toUpperCase();

            List<String> allowedFilterModes = Arrays.stream(RecordStatus.values())
                    .map(Enum::name)
                    .collect(Collectors.toList());
            if(allowedFilterModes.contains(filterModeInUpperCase)){
                records = records.stream()
                        .filter(record -> record.getStatus() == RecordStatus.valueOf(filterModeInUpperCase))
                        .collect(Collectors.toList());
            }
        }

       return new RecordsContainerDto(currentUser.getName(), records, numberOfDoneRecords, numberOfActiveRecords);
    }

    public void addRecord(String title){
        if(title!=null && !title.isBlank()){
            User user = userService.getCurrentUser();
            recordRepository.save(new Record(title, user));
        }
    }

    public void updateRecordStatus(int id, RecordStatus status) {
        recordRepository.update(id, status);
    }

    public void deleteRecord(int id){
        recordRepository.deleteById(id);
    }
}
