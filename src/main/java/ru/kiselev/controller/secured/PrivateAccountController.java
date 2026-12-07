package ru.kiselev.controller.secured;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kiselev.entity.RecordStatus;
import ru.kiselev.entity.User;
import ru.kiselev.entity.dto.RecordsContainerDto;
import ru.kiselev.service.RecordService;
import ru.kiselev.service.UserService;

@Controller
@RequestMapping("/account")
public class PrivateAccountController {

    private final RecordService recordService;
    private final UserService userService;

    @Autowired
    public PrivateAccountController(RecordService recordService, UserService userService) {
        this.recordService = recordService;
        this.userService = userService;
    }

    @GetMapping
    public String getMainPage(
            Model model,
            @RequestParam(name = "filter", required = false) String filterMode
    ){

        RecordsContainerDto container = recordService.findAllRecords(filterMode);
        model.addAttribute("userName", container.getUsername());
        model.addAttribute("records", container.getRecords());
        model.addAttribute("numberOfDoneRecords", container.getNumberOfDoneRecords());
        model.addAttribute("numberOfActiveRecords", container.getNumberOfActiveRecords());
        return  "private/account-page";
    }

    @PostMapping(value = "/add-record")
    public String addRecord(@RequestParam String title){
        recordService.addRecord(title);
        return  "redirect:/account";
    }

    @PostMapping(value = "/make-record-done")
    public String makeRecordDone(@RequestParam int id,
                                 @RequestParam(name = "filter", required = false) String filterMode){
        recordService.updateRecordStatus(id, RecordStatus.DONE);
        return  "redirect:/account"+(filterMode!=null && !filterMode.isBlank() ? "?filter="+filterMode : "");
    }

    @PostMapping(value = "/delete-record")
    public String deleteRecord(@RequestParam int id,
                               @RequestParam(name = "filter", required = false) String filterMode){
        recordService.deleteRecord(id);
        return  "redirect:/account"+(filterMode!=null && !filterMode.isBlank() ? "?filter="+filterMode : "");
    }

}
