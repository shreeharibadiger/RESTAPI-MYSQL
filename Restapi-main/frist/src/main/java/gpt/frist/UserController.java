package gpt.frist;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String index(Model model) {
        return "index";
    }

    @GetMapping("/user")
    public String getUser(@RequestParam String firstname, Model model) {
        List<User> users = userRepository.findByFirstname(firstname);
        if (!users.isEmpty()) {
            User user = users.get(0);
            model.addAttribute("firstname", user.getFirstname());
            model.addAttribute("lastname", user.getLastname());
            model.addAttribute("message", "User found successfully!");
            return "Welcome";
        }
        model.addAttribute("message", "User not found!");
        return "index";
    }

    @PostMapping("/register")
    public String createUser(@ModelAttribute User user, Model model) {
        userRepository.save(user);
        model.addAttribute("firstname", user.getFirstname());
        model.addAttribute("lastname", user.getLastname());
        model.addAttribute("message", "User created successfully!");
        return "Welcome";
    }

    // UPDATE USER (no JS)
    @PostMapping("/user/update")
    public String updateUser(@RequestParam Long id,
                             @RequestParam String firstname,
                             @RequestParam String lastname,
                             RedirectAttributes redirectAttributes) {

        Optional<User> existingUserOpt = userRepository.findById(id);

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            existingUser.setFirstname(firstname);
            existingUser.setLastname(lastname);
            userRepository.save(existingUser);

            redirectAttributes.addFlashAttribute("message", "User updated successfully!");
            return "redirect:/";
        }

        redirectAttributes.addFlashAttribute("message", "User not found!");
        return "redirect:/";
    }

    // DELETE USER (no JS)
    @PostMapping("/user/delete")
    public String deleteUser(@RequestParam Long id, RedirectAttributes redirectAttributes) {

        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            userRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "User deleted successfully!");
            return "redirect:/";
        }

        redirectAttributes.addFlashAttribute("message", "User not found!");
        return "redirect:/";
    }
}
