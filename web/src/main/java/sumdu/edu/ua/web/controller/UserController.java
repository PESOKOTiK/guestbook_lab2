package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

import java.security.Principal;

@Controller
public class UserController {

    private final CommentService commentService;
    private final UserService userService;

    public UserController(CommentService commentService, UserService userService) {
        this.commentService = commentService;
        this.userService = userService;
    }

    @GetMapping("/users/{id}/comments")
    public String userComments(@PathVariable("id") Long id, Model model) {
        User target = userService.findById(id);
        model.addAttribute("comments", commentService.getCommentsByUser(id));
        model.addAttribute("username", target.getUsername());
        return "user-comments";
    }

    @GetMapping("/comments")
    public String myComments(Principal principal, Model model) {
        User current = userService.findByUsername(principal.getName());
        model.addAttribute("comments", commentService.getCommentsByUser(current.getId()));
        model.addAttribute("username", current.getUsername());
        return "user-comments";
    }
}
