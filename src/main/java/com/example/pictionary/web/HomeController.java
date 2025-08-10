package com.example.pictionary.web;

import com.example.pictionary.model.GameSession;
import com.example.pictionary.repo.GameSessionRepository;
import com.example.pictionary.repo.PlayerRepository;
import com.example.pictionary.web.dto.StartGameForm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final GameSessionRepository sessionRepo;
    private final PlayerRepository playerRepository;

    @GetMapping("/")
    public String index(Model model, @ModelAttribute("message") String message, @RequestParam("lastScore") Optional<Integer> lastScore) {
        model.addAttribute("startGameForm", new StartGameForm("","","","",""));
        List<GameSession> top = sessionRepo.topByScoreThenTime(10);
        model.addAttribute("leaderboard", top);
        return "main";
    }

    @PostMapping("/play")
    public String start(@Valid @ModelAttribute StartGameForm form, BindingResult br, RedirectAttributes ra) {
         // basic field errors
        if (br.hasErrors()) {
            ra.addFlashAttribute("error", "Please fill Team, Player 1 Name & GPN.");
            return "redirect:/";
        }

        // same GPN for both players?
        if (form.player2Gpn() != null && !form.player2Gpn().isBlank()
                && form.player1Gpn().equalsIgnoreCase(form.player2Gpn())) {
            ra.addFlashAttribute("error", "Player 1 and Player 2 cannot have the same GPN.");
            return "redirect:/";
        }

        // team name already in an active game?
        if (playerRepository.existsByTeamName(form.teamName())) {
            ra.addFlashAttribute("error", "This team name is already taken. Please provide another.");
            return "redirect:/";
        }

        // GPN already active?
        if (playerRepository.existsByGpn(form.player1Gpn()) ||
                (form.player2Gpn()!=null && !form.player2Gpn().isBlank() && playerRepository.existsByGpn(form.player2Gpn()))) {
            ra.addFlashAttribute("error", "One of the GPNs is already register in the system.");
            return "redirect:/";
        }

        return "redirect:/game/start?teamName=" + form.teamName()
                + "&p1Name=" + form.player1Name()
                + "&p1Gpn=" + form.player1Gpn()
                + (form.player2Name()!=null? "&p2Name=" + form.player2Name():"")
                + (form.player2Gpn()!=null? "&p2Gpn=" + form.player2Gpn():"");
    }
}
