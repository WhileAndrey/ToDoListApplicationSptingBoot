package ru.kiselev.controller.secured;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.kiselev.entity.User;
import ru.kiselev.entity.UserRole;
import ru.kiselev.service.UserService;

import javax.swing.text.html.Option;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class PrivateAdminController {
   private final UserService userService;

   @Autowired
   public PrivateAdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String getManagementPage(Model model) {
       User user =userService.getCurrentUser();

       model.addAttribute("userName", user.getName());

       if(user.isAdmin()) {
           List<User> candidatesToDelete = userService.findAllByRoleIn(
                   Collections.singleton(UserRole.USER)
           );

           model.addAttribute("candidatesToDelete", candidatesToDelete);

       }
       else if(user.isSuperAdmin()) {
           List<User> candidatesToDelete = userService.findAllByRoleIn(
                   Arrays.asList(UserRole.USER, UserRole.ADMIN)
           );

           List<User> candidatesToUpgrade  = candidatesToDelete.stream()
                   .filter(User::isSimpleUser)
                   .toList();

           model.addAttribute("candidatesToDelete", candidatesToDelete);
           model.addAttribute("candidatesToUpgrade", candidatesToUpgrade);
       }

        return "/private/admin/management-page";
    }

    @PostMapping("/delete-user")
    public String deleteUser(@RequestParam int id) {
        Optional<User> userToBeDeletedOptional = userService.findById(id);

        if (!userToBeDeletedOptional.isEmpty()) {
            User userToBeDeleted = userToBeDeletedOptional.get();
            User currentUser = userService.getCurrentUser();

            if (!userToBeDeleted.isSuperAdmin()
                    && (!userToBeDeleted.isAdmin()
                    || currentUser.isSuperAdmin())) {
                userService.deleteById(id);
            }
        }

        return "redirect:/admin";
    }
}
