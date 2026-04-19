package com.example.tfg.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller

public class LoginController {

    /**
     * GET /login
     * Muestra el formulario de login.
     * Spring Security redirige aquí automáticamente cuando no hay sesión.
     *
     * @param error   presente si las credenciales son incorrectas
     * @param logout  presente si el usuario acaba de cerrar sesión
     */
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error",  required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMsg", "Usuario o contraseña incorrectos.");
        }

        if (logout != null) {
            model.addAttribute("logoutMsg", "Sesión cerrada correctamente.");
        }

        return "Admin/login"; // → src/main/resources/templates/login.html
    }
}