package com.example.pictionary.web;

import com.example.pictionary.model.ImageCard;
import com.example.pictionary.service.GameService;
import com.example.pictionary.web.dto.AnswerForm;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/game")
public class GameController {

    private final GameService gameService;

    @GetMapping("/start")
    public String start(@RequestParam String teamName,
                        @RequestParam String p1Name,
                        @RequestParam String p1Gpn,
                        @RequestParam(required=false) String p2Name,
                        @RequestParam(required=false) String p2Gpn,
                        HttpSession session,
                        RedirectAttributes ra) {
     /*   var gs = gameService.startSession(teamName, p1Name, p1Gpn, p2Name, p2Gpn);
        session.setAttribute("sessionId", gs.getId());
        return "redirect:/game/play";*/


        // GameController.java (/start)
        var gs = gameService.startSession(teamName, p1Name, p1Gpn, p2Name, p2Gpn);
        session.setAttribute("sessionId", gs.getId());

        List<Long> deck = new ArrayList<>(gameService.findAllIds());
        Collections.shuffle(deck);
        session.setAttribute("deck", deck);
        session.setAttribute("score", 0);
        return "redirect:/game/play";

    }

    @GetMapping("/play")
    public String play(@RequestParam(required=false) Long prevId, HttpSession httpSession, Model model, RedirectAttributes ra) {
        Long sessionId = (Long) httpSession.getAttribute("sessionId");
        if (sessionId == null) {
            ra.addFlashAttribute("message", "No active session. Start again.");
            return "redirect:/";
        }

        List<Long> deck = (List<Long>) httpSession.getAttribute("deck");
        if (deck == null || deck.isEmpty()) {
            int score = (Integer) httpSession.getAttribute("score");
            gameService.endSession(sessionId, score);
            ra.addFlashAttribute("lastScore", score);
            return "redirect:/";
        }

        Long nextId = deck.remove(0); // pop front → no repeats
        httpSession.setAttribute("deck", deck);

        ImageCard card = gameService.findImageCardById(nextId);

        System.out.println(">>>> card : "+ card);
        int words = card.getAnswer().split("\\s+").length;
        model.addAttribute("card", card);
        model.addAttribute("words", words);
        model.addAttribute("answerForm", new AnswerForm(card.getAnswer(), card.getId(), card.getTimerSeconds(), sessionId));
        return "play";
    }


    @PostMapping("/submit")
    public String submit(@ModelAttribute AnswerForm form, HttpSession httpSession, RedirectAttributes ra) {
        var cardId = form.imageId();
        System.out.println(">>> form : " + form);

        ImageCard card = gameService.findImageCardById(form.imageId());
        // fetch full card via service
        System.out.println(">>> Submit card : " + card);
        boolean correct = gameService.isCorrect(card, form.answer());

        // track cumulative score in session
        Integer currentScore = (Integer) httpSession.getAttribute("score");
        if (currentScore == null) currentScore = 0;

        if (correct) {
            currentScore += 10;
            httpSession.setAttribute("score", currentScore);
            return "redirect:/game/play?prevId=" + card.getId();
        } else {
            // End session
            Long sessionId = (Long) httpSession.getAttribute("sessionId");
            gameService.endSession(sessionId, currentScore);
            ra.addFlashAttribute("message", "Game over!");
            ra.addFlashAttribute("lastScore", currentScore);
            return "redirect:/";
        }
    }


    @PostMapping("/timeout")
    public String timeout(@ModelAttribute AnswerForm form, HttpSession s, RedirectAttributes ra) {

        Integer score = (Integer) s.getAttribute("score");
        var gs = gameService.endSession(form.sessionId(), score);
        ra.addFlashAttribute("message", "⏱️ Time up!");
        ra.addFlashAttribute("lastScore", score);
        return "redirect:/";
    }
}
